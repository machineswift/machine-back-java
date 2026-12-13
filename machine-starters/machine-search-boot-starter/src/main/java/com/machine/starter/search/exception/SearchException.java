package com.machine.starter.search.exception;

import lombok.Getter;

/**
 * 搜索基础设施统一异常。
 */
@Getter
public class SearchException extends RuntimeException {

    private final String code;

    private final boolean retryable;

    private final Integer status;

    private final String index;

    private final String docId;

    public SearchException(String code,
                           String message) {
        this(code, message, null, false, null, null, null);
    }

    public SearchException(String code,
                           String message,
                           Throwable cause) {
        this(code, message, cause, false, null, null, null);
    }

    public SearchException(String code,
                           String message,
                           Throwable cause,
                           boolean retryable,
                           Integer status,
                           String index,
                           String docId) {
        super(message, cause);
        this.code = code;
        this.retryable = retryable;
        this.status = status;
        this.index = index;
        this.docId = docId;
    }

}
