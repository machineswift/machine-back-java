package com.machine.starter.search.search;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HitsMetadata;
import com.machine.starter.search.SearchProperties;
import com.machine.starter.search.exception.ElasticsearchExceptionTranslator;
import com.machine.starter.search.exception.SearchException;
import com.machine.starter.search.index.IndexCoordinates;
import com.machine.starter.search.observability.SearchMetrics;
import com.machine.starter.search.query.SearchAfterCodec;
import com.machine.starter.search.query.SearchQuery;
import com.machine.starter.search.query.SearchRequestFactory;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 基于原生 Java Client 的查询实现。
 */
@Slf4j
public class DefaultSearchTemplate implements SearchTemplate {

    private static final Duration DEFAULT_PIT_KEEP_ALIVE = Duration.ofMinutes(5);

    private final ElasticsearchClient client;

    private final SearchRequestFactory requestFactory;

    private final SearchAfterCodec searchAfterCodec;

    private final SearchProperties properties;

    private final ElasticsearchExceptionTranslator translator;

    private final SearchMetrics metrics;

    public DefaultSearchTemplate(ElasticsearchClient client,
                                 SearchRequestFactory requestFactory,
                                 SearchAfterCodec searchAfterCodec,
                                 SearchProperties properties,
                                 ElasticsearchExceptionTranslator translator,
                                 SearchMetrics metrics) {
        this.client = client;
        this.requestFactory = requestFactory;
        this.searchAfterCodec = searchAfterCodec;
        this.properties = properties;
        this.translator = translator;
        this.metrics = metrics;
    }

    @Override
    public <T> SearchPageResult<T> search(SearchQuery query,
                                          Class<T> type,
                                          IndexCoordinates index) {
        long start = System.nanoTime();
        boolean success = false;
        SearchRequestFactory.PreparedSearch prepared = requestFactory.prepare(query, index);
        try {
            SearchOutcome<T> outcome = doSearch(prepared, query, type, index);
            SearchResponse<T> response = outcome.response();
            HitsMetadata<T> hits = response.hits();
            long total = hits.total() == null ? 0L : hits.total().value();
            List<Hit<T>> hitList = hits.hits();

            List<String> ids = new ArrayList<>(hitList.size());
            List<T> records = new ArrayList<>(hitList.size());
            for (Hit<T> hit : hitList) {
                ids.add(hit.id());
                if (hit.source() != null) {
                    records.add(hit.source());
                }
            }

            String nextToken = null;
            List<Object> lastSortValues = List.of();
            if (!hitList.isEmpty()) {
                List<FieldValue> sortValues = hitList.getLast().sort();
                nextToken = searchAfterCodec.encode(outcome.pitId(), sortValues);
                if (sortValues != null && !sortValues.isEmpty()) {
                    lastSortValues = sortValues.stream().map(FieldValue::_get).toList();
                }
            }
            success = true;
            return new SearchPageResult<>(ids, records, total, nextToken, outcome.pitId(), lastSortValues);
        } catch (SearchException e) {
            throw e;
        } catch (Exception e) {
            log.error("ES 查询失败，index={}，body={}", index.index(), prepared.body(), e);
            throw translator.translate("search", index.index(), null, e);
        } finally {
            long elapsedNanos = System.nanoTime() - start;
            if (metrics != null) {
                metrics.record("search", elapsedNanos, success);
            }
            slowLog(prepared, index, elapsedNanos);
        }
    }

    @Override
    public SearchPageResult<Map> searchIds(SearchQuery query,
                                           IndexCoordinates index) {
        return search(query, Map.class, index);
    }

    @Override
    public long count(SearchQuery query,
                      IndexCoordinates index) {
        SearchQuery countQuery = query.toBuilder()
                .from(null)
                .searchAfter(null)
                .size(0)
                .fetchSource(false)
                .build();
        return search(countQuery, Map.class, index).total();
    }

    @Override
    public boolean exists(SearchQuery query,
                          IndexCoordinates index) {
        SearchQuery existsQuery = query.toBuilder()
                .from(null)
                .searchAfter(null)
                .size(1)
                .fetchSource(false)
                .build();
        return !search(existsQuery, Map.class, index).ids().isEmpty();
    }

    @Override
    public String openPit(IndexCoordinates index,
                          Duration keepAlive) {
        Duration effectiveKeepAlive = keepAlive == null ? DEFAULT_PIT_KEEP_ALIVE : keepAlive;
        try {
            return client.openPointInTime(o -> o.index(index.index())
                    .keepAlive(t -> t.time(Math.max(1L, effectiveKeepAlive.toSeconds()) + "s"))).id();
        } catch (Exception e) {
            throw translator.translate("openPit", index.index(), null, e);
        }
    }

    @Override
    public void closePit(String pitId) {
        if (pitId == null || pitId.isBlank()) {
            return;
        }
        try {
            client.closePointInTime(c -> c.id(pitId));
        } catch (Exception e) {
            log.warn("关闭 PIT 失败，pitId={}", pitId, e);
        }
    }

    @Override
    public <T> T execute(ClientCallback<T> callback) {
        try {
            return callback.execute(client);
        } catch (SearchException e) {
            throw e;
        } catch (Exception e) {
            throw translator.translate("execute", e);
        }
    }

    private <T> SearchOutcome<T> doSearch(SearchRequestFactory.PreparedSearch prepared,
                                          SearchQuery query,
                                          Class<T> type,
                                          IndexCoordinates index) throws Exception {
        boolean usePit = query.getPitId() != null && !query.getPitId().isBlank();
        try {
            return new SearchOutcome<>(client.search(prepared.request(), type),
                    usePit ? query.getPitId() : null);
        } catch (Exception e) {
            if (usePit) {
                log.warn("PIT 查询失败，退化为普通查询，pitId={}", query.getPitId(), e);
                SearchRequestFactory.PreparedSearch fallback = requestFactory.prepare(query, index, false);
                return new SearchOutcome<>(client.search(fallback.request(), type), null);
            }
            throw e;
        }
    }

    private void slowLog(SearchRequestFactory.PreparedSearch prepared,
                         IndexCoordinates index,
                         long elapsedNanos) {
        long threshold = properties.getQuery().getSlowQueryThresholdMs();
        if (threshold <= 0) {
            return;
        }
        long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(elapsedNanos);
        if (elapsedMillis >= threshold) {
            log.warn("ES 慢查询，耗时 {}ms，index={}，body={}", elapsedMillis, index.index(), prepared.body());
        }
    }

    private record SearchOutcome<T>(SearchResponse<T> response,
                                    String pitId) {
    }

}
