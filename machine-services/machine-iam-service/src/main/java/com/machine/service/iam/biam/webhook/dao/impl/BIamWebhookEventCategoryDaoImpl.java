package com.machine.service.iam.biam.webhook.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventCategoryDao;
import com.machine.service.iam.biam.webhook.dao.mapper.BIamWebhookEventCategoryMapper;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventCategoryEntity;
import com.machine.starter.redis.command.CustomerRedisCommands;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

import static com.machine.starter.redis.constant.RedisPrefix4BIamConstant.WebhookEndpoint.BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY;
import static com.machine.starter.redis.constant.RedisPrefix4BIamConstant.WebhookEventCategory.BIAM_WEBHOOK_EVENT_CATEGORY_TREE_KEY;

@Repository
public class BIamWebhookEventCategoryDaoImpl implements IBIamWebhookEventCategoryDao {

    @Autowired
    private CustomerRedisCommands customerRedisCommands;

    @Autowired
    private BIamWebhookEventCategoryMapper webhookEventCategoryMapper;

    @Override
    public String insert(BIamWebhookEventCategoryEntity entity) {
        webhookEventCategoryMapper.insert(entity);

        customerRedisCommands.del(BIAM_WEBHOOK_EVENT_CATEGORY_TREE_KEY);
        customerRedisCommands.del(BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY);
        return entity.getId();
    }

    @Override
    public int delete(String id) {
        BIamWebhookEventCategoryEntity dbEntity = webhookEventCategoryMapper.selectById(id);
        if (dbEntity == null) {
            return 0;
        }
        int count = webhookEventCategoryMapper.deleteById(id);

        customerRedisCommands.del(BIAM_WEBHOOK_EVENT_CATEGORY_TREE_KEY);
        customerRedisCommands.del(BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY);
        return count;
    }

    @Override
    public int update(BIamWebhookEventCategoryEntity entity) {
        BIamWebhookEventCategoryEntity dbEntity = webhookEventCategoryMapper.selectById(entity.getId());
        if (dbEntity == null) {
            return 0;
        }
        int count = webhookEventCategoryMapper.updateById(entity);

        customerRedisCommands.del(BIAM_WEBHOOK_EVENT_CATEGORY_TREE_KEY);
        customerRedisCommands.del(BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY);
        return count;
    }

    @Override
    public long countById(String id) {
        Wrapper<BIamWebhookEventCategoryEntity> wrapper = new LambdaQueryWrapper<BIamWebhookEventCategoryEntity>()
                .eq(BIamWebhookEventCategoryEntity::getId, id);
        return webhookEventCategoryMapper.selectCount(wrapper);
    }

    @Override
    public long countByIdSet(Set<String> idSet) {
        if (CollectionUtil.isEmpty(idSet)) {
            return 0L;
        }

        Wrapper<BIamWebhookEventCategoryEntity> wrapper = new LambdaQueryWrapper<BIamWebhookEventCategoryEntity>()
                .in(BIamWebhookEventCategoryEntity::getId, idSet);
        return webhookEventCategoryMapper.selectCount(wrapper);
    }

    @Override
    public BIamWebhookEventCategoryEntity getById(String id) {
        return webhookEventCategoryMapper.selectById(id);
    }

    @Override
    public BIamWebhookEventCategoryEntity getByParentIdAndName(String parentId,
                                                              String name) {
        Wrapper<BIamWebhookEventCategoryEntity> wrapper = new LambdaQueryWrapper<BIamWebhookEventCategoryEntity>()
                .eq(BIamWebhookEventCategoryEntity::getParentId, parentId)
                .eq(BIamWebhookEventCategoryEntity::getName, name);
        return webhookEventCategoryMapper.selectOne(wrapper);
    }

    @Override
    public boolean existsByParentId(String parentId) {
        Wrapper<BIamWebhookEventCategoryEntity> wrapper = new LambdaQueryWrapper<BIamWebhookEventCategoryEntity>()
                .eq(BIamWebhookEventCategoryEntity::getParentId, parentId);
        return webhookEventCategoryMapper.exists(wrapper);
    }

    @Override
    public List<BIamWebhookEventCategoryEntity> listAll() {
        return webhookEventCategoryMapper.selectList(new LambdaQueryWrapper<>());
    }
}
