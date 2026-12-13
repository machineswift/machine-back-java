package com.machine.starter.search.exception;

/**
 * 搜索基础设施错误码。
 */
public final class SearchErrorCode {

    public static final String SEARCH_FAILED = "search.failed";

    public static final String CLIENT_INIT_FAILED = "search.client.init.failed";

    public static final String INDEX_INIT_FAILED = "search.index.init.failed";

    public static final String INDEX_CREATE_FAILED = "search.index.create.failed";

    public static final String ALIAS_OPERATION_FAILED = "search.index.alias.failed";

    public static final String QUERY_FAILED = "search.query.failed";

    public static final String BULK_FAILED = "search.bulk.failed";

    public static final String SYNC_FAILED = "search.sync.failed";

    public static final String RECONCILE_SCAN_FAILED = "search.reconcile.scan.failed";

    public static final String PIT_OPERATION_FAILED = "search.pit.failed";

    public static final String NOT_FOUND = "search.not.found";

    public static final String TOO_MANY_REQUESTS = "search.too.many.requests";

    public static final String SERVER_ERROR = "search.server.error";

    private SearchErrorCode() {
    }

}
