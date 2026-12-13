package com.machine.starter.search.observability;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.machine.starter.search.SearchAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

/**
 * 存在 Actuator 健康检查能力时注册 ES 健康指示器。
 */
@AutoConfiguration(after = SearchAutoConfiguration.class)
@ConditionalOnClass(name = "org.springframework.boot.health.contributor.HealthIndicator")
@ConditionalOnProperty(prefix = "machine.search.health", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SearchHealthAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public SearchHealthIndicator searchHealthIndicator(ElasticsearchClient client) {
        return new SearchHealthIndicator(client);
    }

}
