package com.machine.starter.search.observability;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.cluster.HealthResponse;
import org.springframework.boot.health.contributor.AbstractHealthIndicator;
import org.springframework.boot.health.contributor.Health;

/**
 * Elasticsearch 集群健康检查。
 */
public class SearchHealthIndicator extends AbstractHealthIndicator {

    private final ElasticsearchClient client;

    public SearchHealthIndicator(ElasticsearchClient client) {
        super("Elasticsearch health check failed");
        this.client = client;
    }

    @Override
    protected void doHealthCheck(Health.Builder builder) throws Exception {
        HealthResponse response = client.cluster().health(h -> h);
        builder.up()
                .withDetail("cluster", response.clusterName())
                .withDetail("status", response.status() == null ? "unknown" : response.status().jsonValue())
                .withDetail("nodes", response.numberOfNodes());
    }

}
