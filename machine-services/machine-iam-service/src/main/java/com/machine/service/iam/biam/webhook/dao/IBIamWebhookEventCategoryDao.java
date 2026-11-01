package com.machine.service.iam.biam.webhook.dao;

import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventCategoryEntity;

import java.util.List;
import java.util.Set;

public interface IBIamWebhookEventCategoryDao {

    String insert(BIamWebhookEventCategoryEntity entity);

    int delete(String id);

    int update(BIamWebhookEventCategoryEntity entity);

    long countById(String id);

    long countByIdSet(Set<String> idSet);

    BIamWebhookEventCategoryEntity getById(String id);

    BIamWebhookEventCategoryEntity getByParentIdAndName(String parentId,
                                                        String name);

    boolean existsByParentId(String parentId);

    List<BIamWebhookEventCategoryEntity> listAll();
}
