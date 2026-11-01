package com.machine.service.iam.biam.webhook.dao.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptTrendOutputDto;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptResultEnum;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookDeliveryAttemptDao;
import com.machine.service.iam.biam.webhook.dao.mapper.BIamWebhookDeliveryAttemptMapper;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookDeliveryAttemptEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public class BIamWebhookDeliveryAttemptDaoImpl implements IBIamWebhookDeliveryAttemptDao {

    @Autowired
    private BIamWebhookDeliveryAttemptMapper webhookDeliveryAttemptMapper;

    @Override
    public String insert(BIamWebhookDeliveryAttemptEntity entity) {
        webhookDeliveryAttemptMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public long countFinishedByEndpointId(String webhookEndpointId, long startTime, long endTime) {
        return webhookDeliveryAttemptMapper.countFinishedByEndpointId(webhookEndpointId, startTime, endTime);
    }

    @Override
    public long countByEndpointIdAndResult(String webhookEndpointId, long startTime, long endTime,
                                           BIamWebhookDeliveryAttemptResultEnum result) {
        return webhookDeliveryAttemptMapper.countByEndpointIdAndResult(
                webhookEndpointId, startTime, endTime, result.getCode());
    }

    @Override
    public boolean exists(String deliveryTaskId, Integer attemptNo) {
        LambdaQueryWrapper<BIamWebhookDeliveryAttemptEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookDeliveryAttemptEntity>()
                        .eq(BIamWebhookDeliveryAttemptEntity::getDeliveryTaskId, deliveryTaskId)
                        .eq(BIamWebhookDeliveryAttemptEntity::getAttemptNo, attemptNo);
        return webhookDeliveryAttemptMapper.selectCount(wrapper) > 0;
    }

    @Override
    public List<BIamWebhookDeliveryAttemptEntity> listByDeliveryTaskId(String deliveryTaskId) {
        Wrapper<BIamWebhookDeliveryAttemptEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookDeliveryAttemptEntity>()
                        .eq(BIamWebhookDeliveryAttemptEntity::getDeliveryTaskId, deliveryTaskId)
                        .orderByAsc(BIamWebhookDeliveryAttemptEntity::getAttemptNo);
        return webhookDeliveryAttemptMapper.selectList(wrapper);
    }

    @Override
    public List<BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto> statisticsByEndpointIdSet(
            Set<String> endpointIdSet, long startTime, long endTime) {
        return webhookDeliveryAttemptMapper.statisticsByEndpointIdSet(endpointIdSet, startTime, endTime);
    }

    @Override
    public List<BIamWebhookDeliveryAttemptTrendOutputDto> trend(BIamWebhookDeliveryAttemptTrendInputDto inputDto) {
        return webhookDeliveryAttemptMapper.trend(inputDto);
    }
}
