package com.machine.starter.search.bulk;

import com.machine.starter.search.index.IndexCoordinates;

import java.util.Collection;

/**
 * 批量写入 / 删除入口。
 */
public interface BulkTemplate {

    BulkResult index(IndexCoordinates index,
                     Collection<BulkDocument> documents,
                     BulkOptions options);

    BulkResult delete(IndexCoordinates index,
                      Collection<String> ids,
                      BulkOptions options);

    default BulkResult index(IndexCoordinates index,
                             Collection<BulkDocument> documents) {
        return index(index, documents, null);
    }

    default BulkResult delete(IndexCoordinates index,
                              Collection<String> ids) {
        return delete(index, ids, null);
    }

}
