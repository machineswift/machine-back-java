package com.machine.starter.search.observability;

/**
 * 无指标实现。
 */
public class NoopSearchMetrics implements SearchMetrics {

    @Override
    public void record(String operation,
                       long durationNanos,
                       boolean success) {
    }

    @Override
    public void recordBulkFailure(int count) {
    }

}
