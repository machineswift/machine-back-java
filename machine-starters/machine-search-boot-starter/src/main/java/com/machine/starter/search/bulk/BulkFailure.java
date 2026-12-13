package com.machine.starter.search.bulk;

/**
 * 单条批量操作的失败明细。
 */
public record BulkFailure(String id,
                          int status,
                          String errorType,
                          String reason,
                          boolean retryable) {
}
