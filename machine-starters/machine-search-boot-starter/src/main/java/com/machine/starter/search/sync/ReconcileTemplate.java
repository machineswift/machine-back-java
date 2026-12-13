package com.machine.starter.search.sync;

import com.machine.starter.search.index.IndexCoordinates;

import java.util.Collection;
import java.util.Set;

/**
 * 索引对账能力。
 */
public interface ReconcileTemplate {

    /**
     * 顺序扫描索引中的全部文档 ID。
     */
    Set<String> scanIds(IndexCoordinates index,
                        String sortField,
                        int batchSize);

    /**
     * 批量删除孤儿文档并刷新索引。
     */
    long deleteOrphans(IndexCoordinates index,
                       Collection<String> orphanIds,
                       int batchSize);

    default Set<String> scanIds(IndexCoordinates index,
                                String sortField) {
        return scanIds(index, sortField, 500);
    }

    default long deleteOrphans(IndexCoordinates index,
                               Collection<String> orphanIds) {
        return deleteOrphans(index, orphanIds, 500);
    }

}
