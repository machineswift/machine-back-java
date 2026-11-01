package com.machine.service.iam.biam.webhook.dao;

import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventCategorySubscriptionEntity;

import java.util.Collection;
import java.util.List;

public interface IBIamWebhookEventCategorySubscriptionDao {

    String insert(BIamWebhookEventCategorySubscriptionEntity entity);

    int deleteByIdSet(Collection<String> idSet);

    long countByEndpointId(String webhookEndpointId);

    long countByCategoryId(String categoryId);

    List<BIamWebhookEventCategorySubscriptionEntity> listByEndpointId(String webhookEndpointId);
}
