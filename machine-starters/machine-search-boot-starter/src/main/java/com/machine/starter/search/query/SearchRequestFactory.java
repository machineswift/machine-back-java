package com.machine.starter.search.query;

import co.elastic.clients.elasticsearch.core.SearchRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.machine.starter.search.SearchProperties;
import com.machine.starter.search.exception.SearchErrorCode;
import com.machine.starter.search.exception.SearchException;
import com.machine.starter.search.index.IndexCoordinates;

import java.io.StringReader;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 将查询模型转换为 SearchRequest。
 */
public class SearchRequestFactory {

    private final SearchProperties properties;

    private final ObjectMapper objectMapper;

    public SearchRequestFactory(SearchProperties properties,
                                ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public PreparedSearch prepare(SearchQuery query,
                                  IndexCoordinates index) {
        return prepare(query, index, true);
    }

    public PreparedSearch prepare(SearchQuery query,
                                  IndexCoordinates index,
                                  boolean allowPit) {
        Map<String, Object> body = buildBody(query, allowPit);
        String json;
        try {
            json = objectMapper.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new SearchException(SearchErrorCode.QUERY_FAILED, "构建查询请求失败", e);
        }
        boolean usePit = allowPit && hasText(query.getPitId());
        String requestJson = json;
        SearchRequest request = SearchRequest.of(s -> {
            if (!usePit) {
                s.index(index.index());
            }
            return s.withJson(new StringReader(requestJson));
        });
        return new PreparedSearch(request, json);
    }

    public Map<String, Object> buildBody(SearchQuery query,
                                         boolean allowPit) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("track_total_hits", query.getTrackTotalHits() != null
                ? query.getTrackTotalHits()
                : properties.getQuery().isDefaultTrackTotalHits());

        Map<String, Object> queryClause = query.getQuery();
        if (queryClause == null) {
            queryClause = query.getFilters().isEmpty()
                    ? SearchConditions.matchAll()
                    : SearchConditions.bool(query.getFilters());
        } else if (!query.getFilters().isEmpty()) {
            Map<String, Object> bool = new LinkedHashMap<>(2);
            bool.put("must", List.of(queryClause));
            bool.put("filter", query.getFilters());
            queryClause = Map.of("bool", bool);
        }
        body.put("query", queryClause);

        if (!query.getSorts().isEmpty()) {
            body.put("sort", query.getSorts());
        }
        if (query.getSize() != null) {
            body.put("size", query.getSize());
        }
        if (!query.getSearchAfter().isEmpty()) {
            body.put("search_after", query.getSearchAfter());
        } else if (query.getFrom() != null) {
            body.put("from", query.getFrom());
        }

        if (!query.isFetchSource()) {
            body.put("_source", false);
        } else if (!query.getIncludes().isEmpty() || !query.getExcludes().isEmpty()) {
            Map<String, Object> source = new LinkedHashMap<>(2);
            if (!query.getIncludes().isEmpty()) {
                source.put("includes", query.getIncludes());
            }
            if (!query.getExcludes().isEmpty()) {
                source.put("excludes", query.getExcludes());
            }
            body.put("_source", source);
        }

        if (allowPit && hasText(query.getPitId())) {
            body.put("pit", Map.of("id", query.getPitId()));
        }
        return body;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public record PreparedSearch(SearchRequest request,
                                 String body) {
    }

}
