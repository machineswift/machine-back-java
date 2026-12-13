package com.machine.starter.search.query;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 常用查询条件构造器，避免业务层直接拼装 Map。
 */
public final class SearchConditions {

    private SearchConditions() {
    }

    public static Map<String, Object> matchAll() {
        return Map.of("match_all", Map.of());
    }

    public static Map<String, Object> term(String field,
                                           Object value) {
        return Map.of("term", Map.of(field, value));
    }

    public static Map<String, Object> terms(String field,
                                            Collection<?> values) {
        return Map.of("terms", Map.of(field, new ArrayList<>(values)));
    }

    public static Map<String, Object> exists(String field) {
        return Map.of("exists", Map.of("field", field));
    }

    public static Map<String, Object> range(String field,
                                            Object gte,
                                            Object lte) {
        Map<String, Object> range = new LinkedHashMap<>(2);
        if (gte != null) {
            range.put("gte", gte);
        }
        if (lte != null) {
            range.put("lte", lte);
        }
        return Map.of("range", Map.of(field, range));
    }

    public static Map<String, Object> wildcard(String field,
                                               String value) {
        return wildcard(field, value, false);
    }

    public static Map<String, Object> wildcard(String field,
                                               String value,
                                               boolean caseInsensitive) {
        Map<String, Object> wildcard = new LinkedHashMap<>(2);
        wildcard.put("value", value);
        if (caseInsensitive) {
            wildcard.put("case_insensitive", true);
        }
        return Map.of("wildcard", Map.of(field, wildcard));
    }

    public static Map<String, Object> bool(List<?> filters) {
        Map<String, Object> bool = new LinkedHashMap<>(1);
        bool.put("filter", new ArrayList<>(filters));
        return Map.of("bool", bool);
    }

    public static Map<String, Object> boolShould(List<?> should,
                                                 int minimumShouldMatch) {
        Map<String, Object> bool = new LinkedHashMap<>(2);
        bool.put("should", new ArrayList<>(should));
        bool.put("minimum_should_match", minimumShouldMatch);
        return Map.of("bool", bool);
    }

    public static Map<String, Object> boolMustNot(Object clause) {
        Map<String, Object> bool = new LinkedHashMap<>(1);
        bool.put("must_not", List.of(clause));
        return Map.of("bool", bool);
    }

}
