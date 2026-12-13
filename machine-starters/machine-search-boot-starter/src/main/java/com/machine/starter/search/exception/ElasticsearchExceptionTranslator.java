package com.machine.starter.search.exception;

/**
 * Elasticsearch 异常翻译器。
 */
public interface ElasticsearchExceptionTranslator {

    default SearchException translate(String operation,
                                      Throwable cause) {
        return translate(operation, null, null, cause);
    }

    SearchException translate(String operation,
                              String index,
                              String docId,
                              Throwable cause);

}
