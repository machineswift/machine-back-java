package com.machine.service.iam.biam.webhook.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventPageQueryInputDto;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventDao;
import com.machine.service.iam.biam.webhook.dao.mapper.BIamWebhookEventMapper;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventEntity;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.starter.redis.command.CustomerRedisCommands;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static com.machine.starter.redis.constant.RedisPrefix4BIamConstant.WebhookEndpoint.BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY;

@Repository
public class BIamWebhookEventDaoImpl implements IBIamWebhookEventDao {

    @Autowired
    private BIamWebhookEventMapper webhookEventMapper;

    @Autowired
    private CustomerRedisCommands customerRedisCommands;

    @Override
    public String insert(BIamWebhookEventEntity entity) {
        webhookEventMapper.insert(entity);

        customerRedisCommands.del(BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY);
        return entity.getId();
    }

    @Override
    public int delete(String id) {
        BIamWebhookEventEntity dbEntity = webhookEventMapper.selectById(id);
        if (dbEntity == null) {
            return 0;
        }
        int count = webhookEventMapper.deleteById(id);
        if (count > 0) {
            customerRedisCommands.del(BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY);
        }
        return count;
    }

    @Override
    public int update(BIamWebhookEventEntity entity) {
        BIamWebhookEventEntity dbEntity = webhookEventMapper.selectById(entity.getId());
        if (dbEntity == null) {
            return 0;
        }
        int count = webhookEventMapper.updateById(entity);
        if (count > 0) {
            customerRedisCommands.del(BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY);
        }
        return count;
    }

    @Override
    public long countByIdSet(Set<String> idSet) {
        if (CollectionUtil.isEmpty(idSet)) {
            return 0L;
        }

        Wrapper<BIamWebhookEventEntity> wrapper = new LambdaQueryWrapper<BIamWebhookEventEntity>()
                .in(BIamWebhookEventEntity::getId, idSet);
        return webhookEventMapper.selectCount(wrapper);
    }

    @Override
    public long countByCode(String code) {
        Wrapper<BIamWebhookEventEntity> wrapper = new LambdaQueryWrapper<BIamWebhookEventEntity>()
                .eq(BIamWebhookEventEntity::getCode, code);
        return webhookEventMapper.selectCount(wrapper);
    }

    @Override
    public long countDeliveryTaskByEventCode(String eventCode) {
        return webhookEventMapper.countDeliveryTaskByEventCode(eventCode);
    }

    @Override
    public BIamWebhookEventEntity getById(String id) {
        return webhookEventMapper.selectById(id);
    }

    @Override
    public boolean existsByCategoryId(String categoryId) {
        Wrapper<BIamWebhookEventEntity> wrapper = new LambdaQueryWrapper<BIamWebhookEventEntity>()
                .eq(BIamWebhookEventEntity::getCategoryId, categoryId);
        return webhookEventMapper.exists(wrapper);
    }

    @Override
    public List<BIamWebhookEventEntity> listSimpleByIdSet(Set<String> idSet) {
        if (CollectionUtil.isEmpty(idSet)) {
            return Collections.emptyList();
        }

        Wrapper<BIamWebhookEventEntity> wrapper = new LambdaQueryWrapper<BIamWebhookEventEntity>()
                .select(BIamWebhookEventEntity::getId,
                        BIamWebhookEventEntity::getCode,
                        BIamWebhookEventEntity::getName)
                .in(BIamWebhookEventEntity::getId, idSet);
        return webhookEventMapper.selectList(wrapper);
    }

    @Override
    public List<BIamWebhookEventEntity> listEnabledSimpleByCategoryIdSet(Set<String> categoryIdSet) {
        if (CollectionUtil.isEmpty(categoryIdSet)) {
            return Collections.emptyList();
        }

        Wrapper<BIamWebhookEventEntity> wrapper = new LambdaQueryWrapper<BIamWebhookEventEntity>()
                .select(BIamWebhookEventEntity::getId,
                        BIamWebhookEventEntity::getCategoryId,
                        BIamWebhookEventEntity::getCode,
                        BIamWebhookEventEntity::getName)
                .eq(BIamWebhookEventEntity::getStatus, StatusEnum.ENABLE)
                .in(BIamWebhookEventEntity::getCategoryId, categoryIdSet);
        return webhookEventMapper.selectList(wrapper);
    }

    @Override
    public List<BIamWebhookEventEntity> listEnabledSimpleByIdSet(Set<String> idSet) {
        if (CollectionUtil.isEmpty(idSet)) {
            return Collections.emptyList();
        }

        Wrapper<BIamWebhookEventEntity> wrapper = new LambdaQueryWrapper<BIamWebhookEventEntity>()
                .select(BIamWebhookEventEntity::getId,
                        BIamWebhookEventEntity::getCode,
                        BIamWebhookEventEntity::getName)
                .eq(BIamWebhookEventEntity::getStatus, StatusEnum.ENABLE)
                .in(BIamWebhookEventEntity::getId, idSet);
        return webhookEventMapper.selectList(wrapper);
    }

    @Override
    public Page<BIamWebhookEventEntity> selectPage(BIamWebhookEventPageQueryInputDto inputDto) {
        IPage<BIamWebhookEventEntity> page = new Page<>(inputDto.getCurrent(), inputDto.getSize());
        return webhookEventMapper.selectPage(inputDto, page);
    }
}
