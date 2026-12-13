package com.machine.starter.search.bulk;

import com.machine.starter.search.sync.RefreshPolicy;

/**
 * 单次批量操作选项，未设置时使用全局默认值。
 */
public record BulkOptions(Integer batchSize,
                          RefreshPolicy refreshPolicy,
                          Integer maxRetries,
                          Long retryBackoffMs) {

    public static BulkOptions defaults() {
        return new BulkOptions(null, null, null, null);
    }

}
