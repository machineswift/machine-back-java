package com.machine.starter.search.observability;

/**
 * 搜索指标采集接口，未引入 Micrometer 时由空实现兜底。
 */
public interface SearchMetrics {

    void record(String operation,
                long durationNanos,
                boolean success);

    void recordBulkFailure(int count);

}
