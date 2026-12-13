package com.machine.starter.search.sync;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.Refresh;
import com.machine.starter.search.exception.ElasticsearchExceptionTranslator;
import com.machine.starter.search.index.IndexCoordinates;

/**
 * 单文档同步实现。
 */
public class DefaultIndexSyncTemplate implements IndexSyncTemplate {

    private static final int STATUS_NOT_FOUND = 404;

    private final ElasticsearchClient client;

    private final ElasticsearchExceptionTranslator translator;

    public DefaultIndexSyncTemplate(ElasticsearchClient client,
                                    ElasticsearchExceptionTranslator translator) {
        this.client = client;
        this.translator = translator;
    }

    @Override
    public void upsert(IndexCoordinates index,
                       String id,
                       Object document,
                       RefreshPolicy refreshPolicy) {
        if (id == null || id.isBlank() || document == null) {
            return;
        }
        try {
            client.index(i -> i.index(index.index())
                    .id(id)
                    .document(document)
                    .refresh(toRefresh(refreshPolicy)));
        } catch (Exception e) {
            throw translator.translate("upsert", index.index(), id, e);
        }
    }

    @Override
    public void delete(IndexCoordinates index,
                       String id,
                       RefreshPolicy refreshPolicy) {
        if (id == null || id.isBlank()) {
            return;
        }
        try {
            client.delete(d -> d.index(index.index())
                    .id(id)
                    .refresh(toRefresh(refreshPolicy)));
        } catch (ElasticsearchException e) {
            if (e.status() != STATUS_NOT_FOUND) {
                throw translator.translate("delete", index.index(), id, e);
            }
        } catch (Exception e) {
            throw translator.translate("delete", index.index(), id, e);
        }
    }

    private Refresh toRefresh(RefreshPolicy refreshPolicy) {
        RefreshPolicy policy = refreshPolicy == null ? RefreshPolicy.NONE : refreshPolicy;
        return switch (policy) {
            case WAIT_UNTIL -> Refresh.WaitFor;
            case IMMEDIATE -> Refresh.True;
            default -> Refresh.False;
        };
    }

}
