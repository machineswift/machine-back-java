package com.machine.service.iam.biam.webhook.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventCategorySubscriptionDao;
import com.machine.service.iam.biam.webhook.dao.mapper.BIamWebhookEventCategorySubscriptionMapper;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventCategorySubscriptionEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public class BIamWebhookEventCategorySubscriptionDaoImpl implements IBIamWebhookEventCategorySubscriptionDao {

    @Autowired
    private BIamWebhookEventCategorySubscriptionMapper webhookEventCategorySubscriptionMapper;

    @Override
    public String insert(BIamWebhookEventCategorySubscriptionEntity entity) {
        webhookEventCategorySubscriptionMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteByIdSet(Collection<String> idSet) {
        if (CollectionUtil.isEmpty(idSet)) {
            return 0;
        }

        Wrapper<BIamWebhookEventCategorySubscriptionEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookEventCategorySubscriptionEntity>()
                        .in(BIamWebhookEventCategorySubscriptionEntity::getId, idSet);
        return webhookEventCategorySubscriptionMapper.delete(wrapper);
    }

    @Override
    public long countByEndpointId(String webhookEndpointId) {
        Wrapper<BIamWebhookEventCategorySubscriptionEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookEventCategorySubscriptionEntity>()
                        .eq(BIamWebhookEventCategorySubscriptionEntity::getWebhookEndpointId, webhookEndpointId);
        return webhookEventCategorySubscriptionMapper.selectCount(wrapper);
    }

    @Override
    public long countByCategoryId(String categoryId) {
        Wrapper<BIamWebhookEventCategorySubscriptionEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookEventCategorySubscriptionEntity>()
                        .eq(BIamWebhookEventCategorySubscriptionEntity::getCategoryId, categoryId);
        return webhookEventCategorySubscriptionMapper.selectCount(wrapper);
    }

    @Override
    public List<BIamWebhookEventCategorySubscriptionEntity> listByEndpointId(String webhookEndpointId) {
        Wrapper<BIamWebhookEventCategorySubscriptionEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookEventCategorySubscriptionEntity>()
                        .eq(BIamWebhookEventCategorySubscriptionEntity::getWebhookEndpointId, webhookEndpointId);
        return webhookEventCategorySubscriptionMapper.selectList(wrapper);
    }
}
