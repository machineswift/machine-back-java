package com.machine.starter.search.observability;

import com.machine.starter.search.SearchAutoConfiguration;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * 存在 Micrometer 时启用指标采集。
 */
@AutoConfiguration(after = SearchAutoConfiguration.class)
@ConditionalOnClass(name = "io.micrometer.core.instrument.MeterRegistry")
public class SearchMetricsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public SearchMetrics searchMetrics(ObjectProvider<MeterRegistry> registryProvider) {
        MeterRegistry registry = registryProvider.getIfAvailable();
        return registry == null ? new NoopSearchMetrics() : new MicrometerSearchMetrics(registry);
    }

}
