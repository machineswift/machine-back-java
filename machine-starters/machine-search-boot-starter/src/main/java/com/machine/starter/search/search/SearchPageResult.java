package com.machine.starter.search.search;

import java.util.List;

/**
 * 统一分页结果。
 */
public final class SearchPageResult<T> {

    private final List<String> ids;

    private final List<T> records;

    private final long total;

    private final String searchAfterToken;

    private final String pitId;

    /**
     * 最后一条命中的排序值，用于对账等内部 search_after 循环。
     */
    private final List<Object> lastSortValues;

    public SearchPageResult(List<String> ids,
                            List<T> records,
                            long total,
                            String searchAfterToken,
                            String pitId,
                            List<Object> lastSortValues) {
        this.ids = ids == null ? List.of() : List.copyOf(ids);
        this.records = records == null ? List.of() : List.copyOf(records);
        this.total = total;
        this.searchAfterToken = searchAfterToken;
        this.pitId = pitId;
        this.lastSortValues = lastSortValues == null ? List.of() : List.copyOf(lastSortValues);
    }

    public List<String> ids() {
        return ids;
    }

    public List<T> records() {
        return records;
    }

    public long total() {
        return total;
    }

    public String searchAfterToken() {
        return searchAfterToken;
    }

    public String pitId() {
        return pitId;
    }

    public List<Object> lastSortValues() {
        return lastSortValues;
    }

}
