package com.machine.starter.search.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

import java.util.concurrent.TimeUnit;

/**
 * Micrometer 指标实现。
 */
public class MicrometerSearchMetrics implements SearchMetrics {

    private static final String OPERATION_METRIC = "machine.search.operation";

    private static final String BULK_FAILURE_METRIC = "machine.search.bulk.failures";

    private final MeterRegistry registry;

    public MicrometerSearchMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void record(String operation,
                       long durationNanos,
                       boolean success) {
        Timer.builder(OPERATION_METRIC)
                .tag("operation", operation)
                .tag("result", success ? "success" : "error")
                .register(registry)
                .record(durationNanos, TimeUnit.NANOSECONDS);
    }

    @Override
    public void recordBulkFailure(int count) {
        if (count <= 0) {
            return;
        }
        Counter.builder(BULK_FAILURE_METRIC)
                .register(registry)
                .increment(count);
    }

}
