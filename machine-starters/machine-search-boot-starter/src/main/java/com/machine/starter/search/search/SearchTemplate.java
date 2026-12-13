package com.machine.starter.search.search;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.machine.starter.search.index.IndexCoordinates;
import com.machine.starter.search.query.SearchQuery;

import java.time.Duration;
import java.util.Map;

/**
 * 查询入口。
 */
public interface SearchTemplate {

    <T> SearchPageResult<T> search(SearchQuery query,
                                   Class<T> type,
                                   IndexCoordinates index);

    SearchPageResult<Map> searchIds(SearchQuery query,
                                    IndexCoordinates index);

    long count(SearchQuery query,
               IndexCoordinates index);

    boolean exists(SearchQuery query,
                   IndexCoordinates index);

    String openPit(IndexCoordinates index,
                   Duration keepAlive);

    void closePit(String pitId);

    /**
     * 逃生舱：极少数高级场景直接使用原生客户端。
     */
    <T> T execute(ClientCallback<T> callback);

    @FunctionalInterface
    interface ClientCallback<T> {

        T execute(ElasticsearchClient client) throws Exception;

    }

}
