package com.machine.service.iam.biam.webhook.service;

import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerOperateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerPolicyUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerResultInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerStateCountOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerStateOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerWindowOutputDto;
import com.machine.sdk.base.model.request.IdRequest;

public interface IBIamWebhookCircuitBreakerService {

    /**
     * 提前探测：OPEN -> HALF_OPEN
     */
    int probe(BIamWebhookCircuitBreakerOperateInputDto inputDto);

    /**
     * 人工重新熔断：HALF_OPEN -> OPEN
     */
    int open(BIamWebhookCircuitBreakerOperateInputDto inputDto);

    /**
     * 熔断器状态与策略
     */
    BIamWebhookCircuitBreakerDetailOutputDto detail(IdRequest request);

    /**
     * 更新熔断策略阈值（带版本号校验），熔断器记录不存在时按该策略新建
     */
    int updatePolicy(BIamWebhookCircuitBreakerPolicyUpdateInputDto inputDto);

    /**
     * 投递前读取生效状态（OPEN 且未到冷却时间时不允许投递）
     */
    BIamWebhookCircuitBreakerStateOutputDto state(IdRequest request);

    /**
     * 上报一次投递结果，推进熔断状态机
     */
    int recordResult(BIamWebhookCircuitBreakerResultInputDto inputDto);

    /**
     * 当前失败窗口统计
     */
    BIamWebhookCircuitBreakerWindowOutputDto window(IdRequest request);

    /**
     * 各熔断状态下的接收端数量
     */
    BIamWebhookCircuitBreakerStateCountOutputDto stateCount();

}