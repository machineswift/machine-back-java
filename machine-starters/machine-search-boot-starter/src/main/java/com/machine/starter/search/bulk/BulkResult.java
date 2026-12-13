package com.machine.starter.search.bulk;

import java.util.List;

/**
 * 批量操作结果。
 */
public record BulkResult(int successCount,
                         List<BulkFailure> failures) {

    public BulkResult {
        failures = failures == null ? List.of() : List.copyOf(failures);
    }

    public boolean hasFailures() {
        return !failures.isEmpty();
    }

    public int failureCount() {
        return failures.size();
    }

}
