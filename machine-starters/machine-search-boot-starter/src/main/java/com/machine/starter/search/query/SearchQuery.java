package com.machine.starter.search.query;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 与 Elasticsearch 客户端解耦的查询模型。
 */
@Getter
public final class SearchQuery {

    private final Map<String, Object> query;

    private final List<Object> filters;

    private final List<Object> sorts;

    private final Long from;

    private final Integer size;

    private final List<Object> searchAfter;

    private final String pitId;

    private final Boolean trackTotalHits;

    private final boolean fetchSource;

    private final List<String> includes;

    private final List<String> excludes;

    private SearchQuery(Builder builder) {
        this.query = builder.query;
        this.filters = List.copyOf(builder.filters);
        this.sorts = List.copyOf(builder.sorts);
        this.from = builder.from;
        this.size = builder.size;
        this.searchAfter = builder.searchAfter == null ? List.of() : List.copyOf(builder.searchAfter);
        this.pitId = builder.pitId;
        this.trackTotalHits = builder.trackTotalHits;
        this.fetchSource = builder.fetchSource;
        this.includes = List.copyOf(builder.includes);
        this.excludes = List.copyOf(builder.excludes);
    }

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        Builder builder = new Builder();
        builder.query = this.query;
        builder.filters = new ArrayList<>(this.filters);
        builder.sorts = new ArrayList<>(this.sorts);
        builder.from = this.from;
        builder.size = this.size;
        builder.searchAfter = this.searchAfter.isEmpty() ? null : new ArrayList<>(this.searchAfter);
        builder.pitId = this.pitId;
        builder.trackTotalHits = this.trackTotalHits;
        builder.fetchSource = this.fetchSource;
        builder.includes = new ArrayList<>(this.includes);
        builder.excludes = new ArrayList<>(this.excludes);
        return builder;
    }

    public static final class Builder {

        private Map<String, Object> query;

        private List<Object> filters = new ArrayList<>();

        private List<Object> sorts = new ArrayList<>();

        private Long from;

        private Integer size;

        private List<Object> searchAfter;

        private String pitId;

        private Boolean trackTotalHits;

        private boolean fetchSource = true;

        private List<String> includes = new ArrayList<>();

        private List<String> excludes = new ArrayList<>();

        public Builder query(Map<String, Object> query) {
            this.query = query;
            return this;
        }

        public Builder filter(Object filter) {
            if (filter != null) {
                this.filters.add(filter);
            }
            return this;
        }

        public Builder filters(Collection<?> filters) {
            if (filters != null) {
                this.filters.addAll(filters);
            }
            return this;
        }

        public Builder sort(Map<String, Object> sort) {
            if (sort != null) {
                this.sorts.add(sort);
            }
            return this;
        }

        public Builder sorts(Collection<?> sorts) {
            if (sorts != null) {
                this.sorts.addAll(sorts);
            }
            return this;
        }

        public Builder from(Long from) {
            if (from != null && from < 0) {
                throw new IllegalArgumentException("from 不能小于 0");
            }
            this.from = from;
            return this;
        }

        public Builder size(Integer size) {
            if (size != null && size < 0) {
                throw new IllegalArgumentException("size 不能小于 0");
            }
            this.size = size;
            return this;
        }

        public Builder searchAfter(Collection<?> searchAfter) {
            this.searchAfter = searchAfter == null ? null : new ArrayList<>(searchAfter);
            return this;
        }

        public Builder pitId(String pitId) {
            this.pitId = pitId;
            return this;
        }

        public Builder trackTotalHits(Boolean trackTotalHits) {
            this.trackTotalHits = trackTotalHits;
            return this;
        }

        public Builder fetchSource(boolean fetchSource) {
            this.fetchSource = fetchSource;
            return this;
        }

        public Builder includes(String... includes) {
            if (includes != null) {
                this.includes.addAll(List.of(includes));
            }
            return this;
        }

        public Builder excludes(String... excludes) {
            if (excludes != null) {
                this.excludes.addAll(List.of(excludes));
            }
            return this;
        }

        public SearchQuery build() {
            return new SearchQuery(this);
        }

    }

}
