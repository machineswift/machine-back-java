package com.machine.starter.search.bulk;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.Refresh;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkResponseItem;
import com.machine.starter.search.SearchProperties;
import com.machine.starter.search.exception.ElasticsearchExceptionTranslator;
import com.machine.starter.search.exception.SearchErrorCode;
import com.machine.starter.search.exception.SearchException;
import com.machine.starter.search.index.IndexCoordinates;
import com.machine.starter.search.observability.SearchMetrics;
import com.machine.starter.search.sync.RefreshPolicy;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * 批量操作实现：分片、部分失败解析、可重试错误退避重试。
 */
public class DefaultBulkTemplate implements BulkTemplate {

    private static final int STATUS_NOT_FOUND = 404;

    private static final int STATUS_TOO_MANY_REQUESTS = 429;

    private static final int STATUS_SERVER_ERROR = 500;

    private static final int DEFAULT_BATCH_SIZE = 500;

    private final ElasticsearchClient client;

    private final SearchProperties properties;

    private final ElasticsearchExceptionTranslator translator;

    private final SearchMetrics metrics;

    public DefaultBulkTemplate(ElasticsearchClient client,
                               SearchProperties properties,
                               ElasticsearchExceptionTranslator translator,
                               SearchMetrics metrics) {
        this.client = client;
        this.properties = properties;
        this.translator = translator;
        this.metrics = metrics;
    }

    @Override
    public BulkResult index(IndexCoordinates index,
                            Collection<BulkDocument> documents,
                            BulkOptions options) {
        if (documents == null || documents.isEmpty()) {
            return new BulkResult(0, List.of());
        }
        List<BulkDocument> items = new ArrayList<>(documents);
        int batchSize = batchSize(options);
        Refresh refresh = refresh(options);

        int success = 0;
        List<BulkFailure> failures = new ArrayList<>();
        for (int from = 0; from < items.size(); from += batchSize) {
            List<BulkDocument> batch = items.subList(from, Math.min(from + batchSize, items.size()));
            BulkResult result = executeWithRetry(batch,
                    b -> executeIndexBulk(index, b, refresh),
                    BulkDocument::id, false, options);
            success += result.successCount();
            failures.addAll(result.failures());
        }
        recordFailures(failures);
        return new BulkResult(success, failures);
    }

    @Override
    public BulkResult delete(IndexCoordinates index,
                             Collection<String> ids,
                             BulkOptions options) {
        if (ids == null || ids.isEmpty()) {
            return new BulkResult(0, List.of());
        }
        List<String> items = new ArrayList<>(ids);
        int batchSize = batchSize(options);
        Refresh refresh = refresh(options);

        int success = 0;
        List<BulkFailure> failures = new ArrayList<>();
        for (int from = 0; from < items.size(); from += batchSize) {
            List<String> batch = items.subList(from, Math.min(from + batchSize, items.size()));
            BulkResult result = executeWithRetry(batch,
                    b -> executeDeleteBulk(index, b, refresh),
                    Function.identity(), true, options);
            success += result.successCount();
            failures.addAll(result.failures());
        }
        recordFailures(failures);
        return new BulkResult(success, failures);
    }

    private <T> BulkResult executeWithRetry(List<T> items,
                                            BulkExecutor<T> executor,
                                            Function<T, String> idExtractor,
                                            boolean delete,
                                            BulkOptions options) {
        int success = 0;
        List<BulkFailure> failures = new ArrayList<>();
        List<T> pending = new ArrayList<>(items);
        int maxRetries = maxRetries(options);
        long backoffMs = retryBackoffMs(options);

        for (int attempt = 0; ; attempt++) {
            BulkResponse response;
            try {
                response = executor.execute(pending);
            } catch (Exception e) {
                throw translator.translate("bulk", e);
            }

            List<T> retry = new ArrayList<>();
            List<BulkResponseItem> responseItems = response.items();
            for (int i = 0; i < responseItems.size(); i++) {
                BulkResponseItem item = responseItems.get(i);
                T source = i < pending.size() ? pending.get(i) : null;
                String id = source == null ? item.id() : idExtractor.apply(source);

                if (item.error() == null) {
                    success++;
                    continue;
                }
                // 删除不存在的文档不算失败
                if (delete && item.status() == STATUS_NOT_FOUND) {
                    success++;
                    continue;
                }

                boolean retryable = isRetryable(item.status());
                if (retryable && source != null && attempt < maxRetries) {
                    retry.add(source);
                } else {
                    failures.add(new BulkFailure(id, item.status(),
                            item.error().type(), item.error().reason(), retryable));
                }
            }

            if (retry.isEmpty()) {
                break;
            }
            pending = retry;
            sleep(retryDelay(backoffMs, attempt));
        }
        return new BulkResult(success, failures);
    }

    private long retryDelay(long baseBackoffMs,
                            int attempt) {
        // 指数退避，最多放大 64 倍
        long multiplier = 1L << Math.clamp(attempt, 0, 6);
        return baseBackoffMs * multiplier;
    }

    private BulkResponse executeIndexBulk(IndexCoordinates index,
                                          List<BulkDocument> documents,
                                          Refresh refresh) throws IOException {
        return client.bulk(b -> {
            b.refresh(refresh);
            for (BulkDocument document : documents) {
                b.operations(op -> op.index(i -> i.index(index.index())
                        .id(document.id())
                        .document(document.source())));
            }
            return b;
        });
    }

    private BulkResponse executeDeleteBulk(IndexCoordinates index,
                                           List<String> ids,
                                           Refresh refresh) throws IOException {
        return client.bulk(b -> {
            b.refresh(refresh);
            for (String id : ids) {
                b.operations(op -> op.delete(d -> d.index(index.index()).id(id)));
            }
            return b;
        });
    }

    private boolean isRetryable(int status) {
        return status == STATUS_TOO_MANY_REQUESTS || status >= STATUS_SERVER_ERROR;
    }

    private void sleep(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SearchException(SearchErrorCode.BULK_FAILED, "批量操作重试被中断", e);
        }
    }

    private void recordFailures(List<BulkFailure> failures) {
        if (metrics != null && !failures.isEmpty()) {
            metrics.recordBulkFailure(failures.size());
        }
    }

    private int batchSize(BulkOptions options) {
        Integer optionValue = options == null ? null : options.batchSize();
        int batchSize = optionValue == null ? properties.getBulk().getBatchSize() : optionValue;
        return batchSize > 0 ? batchSize : DEFAULT_BATCH_SIZE;
    }

    private int maxRetries(BulkOptions options) {
        Integer optionValue = options == null ? null : options.maxRetries();
        int maxRetries = optionValue == null ? properties.getBulk().getMaxRetries() : optionValue;
        return Math.max(0, maxRetries);
    }

    private long retryBackoffMs(BulkOptions options) {
        Long optionValue = options == null ? null : options.retryBackoffMs();
        long backoff = optionValue == null ? properties.getBulk().getRetryBackoffMs() : optionValue;
        return Math.max(0L, backoff);
    }

    private Refresh refresh(BulkOptions options) {
        RefreshPolicy policy = options != null && options.refreshPolicy() != null
                ? options.refreshPolicy()
                : parseRefreshPolicy(properties.getBulk().getRefreshPolicy());
        return switch (policy) {
            case WAIT_UNTIL -> Refresh.WaitFor;
            case IMMEDIATE -> Refresh.True;
            default -> Refresh.False;
        };
    }

    private RefreshPolicy parseRefreshPolicy(String value) {
        if (value == null || value.isBlank()) {
            return RefreshPolicy.NONE;
        }
        try {
            return RefreshPolicy.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return RefreshPolicy.NONE;
        }
    }

    @FunctionalInterface
    private interface BulkExecutor<T> {

        BulkResponse execute(List<T> batch) throws IOException;

    }

}
