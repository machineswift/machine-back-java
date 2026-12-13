package com.machine.starter.search.sync;

import com.machine.starter.search.bulk.BulkFailure;
import com.machine.starter.search.bulk.BulkResult;
import com.machine.starter.search.bulk.BulkTemplate;
import com.machine.starter.search.exception.SearchErrorCode;
import com.machine.starter.search.exception.SearchException;
import com.machine.starter.search.index.IndexCoordinates;
import com.machine.starter.search.index.IndexManager;
import com.machine.starter.search.query.SearchConditions;
import com.machine.starter.search.query.SearchQuery;
import com.machine.starter.search.search.SearchPageResult;
import com.machine.starter.search.search.SearchTemplate;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 对账实现：search_after 顺序扫描 + 分批清理孤儿文档。
 */
public class DefaultReconcileTemplate implements ReconcileTemplate {

    private static final int DEFAULT_BATCH_SIZE = 500;

    private final SearchTemplate searchTemplate;

    private final BulkTemplate bulkTemplate;

    private final IndexManager indexManager;

    public DefaultReconcileTemplate(SearchTemplate searchTemplate,
                                    BulkTemplate bulkTemplate,
                                    IndexManager indexManager) {
        this.searchTemplate = searchTemplate;
        this.bulkTemplate = bulkTemplate;
        this.indexManager = indexManager;
    }

    @Override
    public Set<String> scanIds(IndexCoordinates index,
                               String sortField,
                               int batchSize) {
        int effectiveBatchSize = batchSize > 0 ? batchSize : DEFAULT_BATCH_SIZE;
        Map<String, Object> sort = new LinkedHashMap<>(1);
        sort.put(sortField, Map.of("order", "asc"));

        Set<String> idSet = new LinkedHashSet<>();
        List<Object> after = null;
        while (true) {
            SearchQuery query = SearchQuery.builder()
                    .query(SearchConditions.matchAll())
                    .sort(sort)
                    .size(effectiveBatchSize)
                    .searchAfter(after)
                    .fetchSource(false)
                    .trackTotalHits(false)
                    .build();
            SearchPageResult<Map> result = searchTemplate.searchIds(query, index);
            if (result.ids().isEmpty()) {
                break;
            }
            idSet.addAll(result.ids());
            if (result.ids().size() < effectiveBatchSize) {
                break;
            }
            after = result.lastSortValues();
            if (after.isEmpty()) {
                break;
            }
        }
        return idSet;
    }

    @Override
    public long deleteOrphans(IndexCoordinates index,
                              Collection<String> orphanIds,
                              int batchSize) {
        if (orphanIds == null || orphanIds.isEmpty()) {
            return 0L;
        }
        int effectiveBatchSize = batchSize > 0 ? batchSize : DEFAULT_BATCH_SIZE;
        List<String> ids = new ArrayList<>(orphanIds);
        for (int from = 0; from < ids.size(); from += effectiveBatchSize) {
            List<String> batch = ids.subList(from, Math.min(from + effectiveBatchSize, ids.size()));
            BulkResult result = bulkTemplate.delete(index, batch);
            if (result.hasFailures()) {
                throw new SearchException(SearchErrorCode.BULK_FAILED,
                        "批量删除索引文档失败：" + result.failures().stream().map(BulkFailure::id).toList());
            }
        }
        // bulk 删除不刷新，主动刷新一次让删除对后续查询立即生效
        indexManager.refresh(index.index());
        return ids.size();
    }

}
