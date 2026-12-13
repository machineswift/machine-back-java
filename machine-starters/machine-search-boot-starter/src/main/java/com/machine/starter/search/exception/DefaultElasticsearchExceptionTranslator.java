package com.machine.starter.search.exception;

import co.elastic.clients.elasticsearch._types.ElasticsearchException;

/**
 * 默认异常翻译：保留 HTTP 状态码与可重试标记。
 */
public class DefaultElasticsearchExceptionTranslator implements ElasticsearchExceptionTranslator {

    private static final int STATUS_NOT_FOUND = 404;

    private static final int STATUS_TOO_MANY_REQUESTS = 429;

    private static final int STATUS_SERVER_ERROR = 500;

    @Override
    public SearchException translate(String operation,
                                     String index,
                                     String docId,
                                     Throwable cause) {
        if (cause instanceof SearchException searchException) {
            return searchException;
        }
        if (cause instanceof ElasticsearchException elasticsearchException) {
            int status = elasticsearchException.status();
            boolean retryable = status == STATUS_TOO_MANY_REQUESTS || status >= STATUS_SERVER_ERROR;
            String code = resolveCode(status);
            return new SearchException(code,
                    operation + " 失败，status=" + status,
                    cause, retryable, status, index, docId);
        }
        return new SearchException(SearchErrorCode.SEARCH_FAILED,
                operation + " 失败", cause, false, null, index, docId);
    }

    private String resolveCode(int status) {
        if (status == STATUS_NOT_FOUND) {
            return SearchErrorCode.NOT_FOUND;
        }
        if (status == STATUS_TOO_MANY_REQUESTS) {
            return SearchErrorCode.TOO_MANY_REQUESTS;
        }
        if (status >= STATUS_SERVER_ERROR) {
            return SearchErrorCode.SERVER_ERROR;
        }
        return SearchErrorCode.SEARCH_FAILED;
    }

}
