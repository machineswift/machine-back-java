package com.machine.starter.search;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest5_client.Rest5ClientTransport;
import co.elastic.clients.transport.rest5_client.low_level.Rest5Client;
import co.elastic.clients.transport.rest5_client.low_level.Rest5ClientBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.machine.sdk.base.config.YamlPropertySourceFactory;
import com.machine.starter.search.bulk.BulkTemplate;
import com.machine.starter.search.bulk.DefaultBulkTemplate;
import com.machine.starter.search.exception.DefaultElasticsearchExceptionTranslator;
import com.machine.starter.search.exception.ElasticsearchExceptionTranslator;
import com.machine.starter.search.exception.SearchErrorCode;
import com.machine.starter.search.exception.SearchException;
import com.machine.starter.search.index.DefaultIndexManager;
import com.machine.starter.search.index.IndexManager;
import com.machine.starter.search.index.brand.BrandIndexManager;
import com.machine.starter.search.observability.NoopSearchMetrics;
import com.machine.starter.search.observability.SearchMetrics;
import com.machine.starter.search.query.SearchAfterCodec;
import com.machine.starter.search.query.SearchRequestFactory;
import com.machine.starter.search.search.DefaultSearchTemplate;
import com.machine.starter.search.search.SearchTemplate;
import com.machine.starter.search.sync.DefaultIndexSyncTemplate;
import com.machine.starter.search.sync.DefaultReconcileTemplate;
import com.machine.starter.search.sync.IndexSyncTemplate;
import com.machine.starter.search.sync.ReconcileTemplate;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.message.BasicHeader;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.PropertySource;
import org.springframework.util.StringUtils;

import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.TimeUnit;

@AutoConfiguration
@EnableConfigurationProperties(SearchProperties.class)
@PropertySource(value = "classpath:machine-search.yml", factory = YamlPropertySourceFactory.class)
public class SearchAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public Rest5Client searchRest5Client(SearchProperties properties) {
        List<String> uriList = properties.getUris() == null ? List.of() : properties.getUris();
        if (uriList.isEmpty()) {
            throw new SearchException(SearchErrorCode.CLIENT_INIT_FAILED,
                    "machine.search.uris 未配置，无法初始化 Elasticsearch 客户端");
        }

        HttpHost[] hosts = new HttpHost[uriList.size()];
        for (int i = 0; i < uriList.size(); i++) {
            try {
                hosts[i] = HttpHost.create(uriList.get(i));
            } catch (URISyntaxException e) {
                throw new SearchException(SearchErrorCode.CLIENT_INIT_FAILED,
                        "machine.search.uris 配置非法：" + uriList.get(i), e);
            }
        }

        Rest5ClientBuilder builder = Rest5Client.builder(hosts)
                .setRequestConfigCallback(requestConfig -> requestConfig
                        .setConnectTimeout(properties.getConnectTimeout(), TimeUnit.MILLISECONDS)
                        .setResponseTimeout(properties.getSocketTimeout(), TimeUnit.MILLISECONDS));

        List<Header> headers = new ArrayList<>(1);
        if (StringUtils.hasText(properties.getApiKey())) {
            headers.add(new BasicHeader("Authorization", "ApiKey " + properties.getApiKey().trim()));
        } else if (StringUtils.hasText(properties.getUsername())) {
            String password = properties.getPassword() == null ? "" : properties.getPassword();
            String credential = Base64.getEncoder()
                    .encodeToString((properties.getUsername() + ":" + password)
                            .getBytes(StandardCharsets.UTF_8));
            headers.add(new BasicHeader("Authorization", "Basic " + credential));
        }
        if (!headers.isEmpty()) {
            builder.setDefaultHeaders(headers.toArray(new Header[0]));
        }
        return builder.build();
    }

    @Bean(destroyMethod = "close")
    @ConditionalOnMissingBean
    public ElasticsearchTransport elasticsearchTransport(Rest5Client rest5Client) {
        return new Rest5ClientTransport(rest5Client, new JacksonJsonpMapper());
    }

    @Bean
    @ConditionalOnMissingBean
    public ElasticsearchClient elasticsearchClient(ElasticsearchTransport transport) {
        return new ElasticsearchClient(transport);
    }

    @Bean
    @ConditionalOnMissingBean
    public ElasticsearchExceptionTranslator elasticsearchExceptionTranslator() {
        return new DefaultElasticsearchExceptionTranslator();
    }

    @Bean
    @ConditionalOnMissingBean
    public IndexManager indexManager(ElasticsearchClient client,
                                     SearchProperties properties,
                                     ElasticsearchExceptionTranslator translator) {
        return new DefaultIndexManager(client, properties, translator);
    }

    @Bean
    @ConditionalOnMissingBean
    public BrandIndexManager brandIndexManager(IndexManager indexManager) {
        return new BrandIndexManager(indexManager);
    }

    @Bean
    @ConditionalOnMissingBean
    public SearchAfterCodec searchAfterCodec(ObjectProvider<ObjectMapper> objectMapperProvider) {
        return new SearchAfterCodec(objectMapperProvider.getIfAvailable(ObjectMapper::new));
    }

    @Bean
    @ConditionalOnMissingBean
    public SearchRequestFactory searchRequestFactory(SearchProperties properties,
                                                     ObjectProvider<ObjectMapper> objectMapperProvider) {
        return new SearchRequestFactory(properties, objectMapperProvider.getIfAvailable(ObjectMapper::new));
    }

    @Bean
    @ConditionalOnMissingBean
    public SearchTemplate searchTemplate(ElasticsearchClient client,
                                         SearchRequestFactory requestFactory,
                                         SearchAfterCodec searchAfterCodec,
                                         SearchProperties properties,
                                         ElasticsearchExceptionTranslator translator,
                                         ObjectProvider<SearchMetrics> metricsProvider) {
        return new DefaultSearchTemplate(client, requestFactory, searchAfterCodec, properties, translator,
                metricsProvider.getIfAvailable(NoopSearchMetrics::new));
    }

    @Bean
    @ConditionalOnMissingBean
    public BulkTemplate bulkTemplate(ElasticsearchClient client,
                                     SearchProperties properties,
                                     ElasticsearchExceptionTranslator translator,
                                     ObjectProvider<SearchMetrics> metricsProvider) {
        return new DefaultBulkTemplate(client, properties, translator,
                metricsProvider.getIfAvailable(NoopSearchMetrics::new));
    }

    @Bean
    @ConditionalOnMissingBean
    public IndexSyncTemplate indexSyncTemplate(ElasticsearchClient client,
                                               ElasticsearchExceptionTranslator translator) {
        return new DefaultIndexSyncTemplate(client, translator);
    }

    @Bean
    @ConditionalOnMissingBean
    public ReconcileTemplate reconcileTemplate(SearchTemplate searchTemplate,
                                               BulkTemplate bulkTemplate,
                                               IndexManager indexManager) {
        return new DefaultReconcileTemplate(searchTemplate, bulkTemplate, indexManager);
    }

}
