package com.machine.service.iam.biam.webhook.dao;

import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookCircuitBreakerEntity;

import java.util.List;
import java.util.Map;

public interface IBIamWebhookCircuitBreakerDao {

    String insert(BIamWebhookCircuitBreakerEntity entity);

    int update(BIamWebhookCircuitBreakerEntity updateEntity);

    /**
     * 半开探测配额抢占：仅当版本未变化、仍是 HALF_OPEN 且已放行数小于上限时自增，返回 1 表示抢占成功
     */
    int claimHalfOpenProbe(String id,
                           long expectedVersion,
                           int maxCalls);

    /**
     * 半开探测回执：放行数减一（不低于 0）
     */
    int releaseHalfOpenProbe(String id,
                             long expectedVersion);

    BIamWebhookCircuitBreakerEntity getByEndpointId(String webhookEndpointId);

    /**
     * 按熔断状态分组统计接收端数量
     */
    List<Map<String, Object>> countGroupByState();

}