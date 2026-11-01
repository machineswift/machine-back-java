package com.machine.service.iam.biam.webhook.dao;

import com.machine.sdk.base.envm.biam.webhook.BIamWebhookSubscriptionActionEnum;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventSubscriptionEntity;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface IBIamWebhookEventSubscriptionDao {

    String insert(BIamWebhookEventSubscriptionEntity entity);

    int deleteByIdSet(Collection<String> idSet);

    int updateAction(String id,
                     BIamWebhookSubscriptionActionEnum action);

    long countByEndpointId(String webhookEndpointId);

    long countByEventId(String eventId);

    /**
     * 批量统计事件的有效订阅（action=SUBSCRIBE）接收端数量
     */
    Map<String, Long> countSubscribeByEventIdSet(Collection<String> eventIdSet);

    List<BIamWebhookEventSubscriptionEntity> listByEndpointId(String webhookEndpointId);
}
