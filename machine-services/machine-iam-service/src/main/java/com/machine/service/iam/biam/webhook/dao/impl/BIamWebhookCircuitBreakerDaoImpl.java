package com.machine.service.iam.biam.webhook.dao.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookCircuitBreakerStateEnum;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookCircuitBreakerDao;
import com.machine.service.iam.biam.webhook.dao.mapper.BIamWebhookCircuitBreakerMapper;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookCircuitBreakerEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class BIamWebhookCircuitBreakerDaoImpl implements IBIamWebhookCircuitBreakerDao {

    @Autowired
    private BIamWebhookCircuitBreakerMapper webhookCircuitBreakerMapper;

    @Override
    public String insert(BIamWebhookCircuitBreakerEntity entity) {
        webhookCircuitBreakerMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int update(BIamWebhookCircuitBreakerEntity updateEntity) {
        return webhookCircuitBreakerMapper.updateById(updateEntity);
    }

    @Override
    public int claimHalfOpenProbe(String id,
                                  long expectedVersion,
                                  int maxCalls) {
        LambdaUpdateWrapper<BIamWebhookCircuitBreakerEntity> wrapper =
                new LambdaUpdateWrapper<BIamWebhookCircuitBreakerEntity>()
                        .eq(BIamWebhookCircuitBreakerEntity::getId, id)
                        .eq(BIamWebhookCircuitBreakerEntity::getVersion, expectedVersion)
                        .eq(BIamWebhookCircuitBreakerEntity::getCircuitState,
                                BIamWebhookCircuitBreakerStateEnum.HALF_OPEN)
                        .lt(BIamWebhookCircuitBreakerEntity::getHalfOpenCalls, maxCalls)
                        .setSql("half_open_calls = half_open_calls + 1, version = version + 1");
        return webhookCircuitBreakerMapper.update(null, wrapper);
    }

    @Override
    public int releaseHalfOpenProbe(String id,
                                    long expectedVersion) {
        LambdaUpdateWrapper<BIamWebhookCircuitBreakerEntity> wrapper =
                new LambdaUpdateWrapper<BIamWebhookCircuitBreakerEntity>()
                        .eq(BIamWebhookCircuitBreakerEntity::getId, id)
                        .eq(BIamWebhookCircuitBreakerEntity::getVersion, expectedVersion)
                        .eq(BIamWebhookCircuitBreakerEntity::getCircuitState,
                                BIamWebhookCircuitBreakerStateEnum.HALF_OPEN)
                        .gt(BIamWebhookCircuitBreakerEntity::getHalfOpenCalls, 0)
                        .setSql("half_open_calls = half_open_calls - 1, version = version + 1");
        return webhookCircuitBreakerMapper.update(null, wrapper);
    }

    @Override
    public BIamWebhookCircuitBreakerEntity getByEndpointId(String webhookEndpointId) {
        Wrapper<BIamWebhookCircuitBreakerEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookCircuitBreakerEntity>()
                        .eq(BIamWebhookCircuitBreakerEntity::getWebhookEndpointId, webhookEndpointId);
        return webhookCircuitBreakerMapper.selectOne(wrapper);
    }


    @Override
    public List<Map<String, Object>> countGroupByState() {
        return webhookCircuitBreakerMapper.countGroupByState();
    }
}
