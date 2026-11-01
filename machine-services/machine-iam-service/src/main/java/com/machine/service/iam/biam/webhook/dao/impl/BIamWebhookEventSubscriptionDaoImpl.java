package com.machine.service.iam.biam.webhook.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookSubscriptionActionEnum;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventSubscriptionDao;
import com.machine.service.iam.biam.webhook.dao.mapper.BIamWebhookEventSubscriptionMapper;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventSubscriptionEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class BIamWebhookEventSubscriptionDaoImpl implements IBIamWebhookEventSubscriptionDao {

    @Autowired
    private BIamWebhookEventSubscriptionMapper webhookEventSubscriptionMapper;

    @Override
    public String insert(BIamWebhookEventSubscriptionEntity entity) {
        webhookEventSubscriptionMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteByIdSet(Collection<String> idSet) {
        if (CollectionUtil.isEmpty(idSet)) {
            return 0;
        }

        Wrapper<BIamWebhookEventSubscriptionEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookEventSubscriptionEntity>()
                        .in(BIamWebhookEventSubscriptionEntity::getId, idSet);
        return webhookEventSubscriptionMapper.delete(wrapper);
    }

    @Override
    public int updateAction(String id,
                            BIamWebhookSubscriptionActionEnum action) {
        BIamWebhookEventSubscriptionEntity entity = new BIamWebhookEventSubscriptionEntity();
        entity.setId(id);
        entity.setAction(action);
        return webhookEventSubscriptionMapper.updateById(entity);
    }

    @Override
    public long countByEndpointId(String webhookEndpointId) {
        Wrapper<BIamWebhookEventSubscriptionEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookEventSubscriptionEntity>()
                        .eq(BIamWebhookEventSubscriptionEntity::getWebhookEndpointId, webhookEndpointId);
        return webhookEventSubscriptionMapper.selectCount(wrapper);
    }

    @Override
    public long countByEventId(String eventId) {
        Wrapper<BIamWebhookEventSubscriptionEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookEventSubscriptionEntity>()
                        .eq(BIamWebhookEventSubscriptionEntity::getEventId, eventId);
        return webhookEventSubscriptionMapper.selectCount(wrapper);
    }

    @Override
    public Map<String, Long> countSubscribeByEventIdSet(Collection<String> eventIdSet) {
        if (CollectionUtil.isEmpty(eventIdSet)) {
            return Collections.emptyMap();
        }

        QueryWrapper<BIamWebhookEventSubscriptionEntity> wrapper = new QueryWrapper<BIamWebhookEventSubscriptionEntity>()
                .select("event_id", "count(*) as cnt")
                .in("event_id", eventIdSet)
                .eq("action", BIamWebhookSubscriptionActionEnum.SUBSCRIBE.getCode())
                .groupBy("event_id");

        List<Map<String, Object>> rowList = webhookEventSubscriptionMapper.selectMaps(wrapper);
        if (CollectionUtil.isEmpty(rowList)) {
            return Collections.emptyMap();
        }

        Map<String, Long> result = new HashMap<>(rowList.size());
        for (Map<String, Object> row : rowList) {
            Object eventId = row.get("event_id");
            Object count = row.get("cnt");
            if (eventId != null && count instanceof Number number) {
                result.put(eventId.toString(), number.longValue());
            }
        }
        return result;
    }

    @Override
    public List<BIamWebhookEventSubscriptionEntity> listByEndpointId(String webhookEndpointId) {
        Wrapper<BIamWebhookEventSubscriptionEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookEventSubscriptionEntity>()
                        .eq(BIamWebhookEventSubscriptionEntity::getWebhookEndpointId, webhookEndpointId)
                        .orderByAsc(BIamWebhookEventSubscriptionEntity::getCreateTime);
        return webhookEventSubscriptionMapper.selectList(wrapper);
    }
}
