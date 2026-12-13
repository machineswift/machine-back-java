package com.machine.starter.search.sync;

import com.machine.starter.search.index.IndexCoordinates;

/**
 * 单文档同步入口。
 */
public interface IndexSyncTemplate {

    void upsert(IndexCoordinates index,
                String id,
                Object document,
                RefreshPolicy refreshPolicy);

    void delete(IndexCoordinates index,
                String id,
                RefreshPolicy refreshPolicy);

    default void upsert(IndexCoordinates index,
                        String id,
                        Object document) {
        upsert(index, id, document, RefreshPolicy.NONE);
    }

    default void delete(IndexCoordinates index,
                        String id) {
        delete(index, id, RefreshPolicy.NONE);
    }

}
