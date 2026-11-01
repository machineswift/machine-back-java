package com.machine.client.iam.biam.webhook;

import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerOperateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerPolicyUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerResultInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerStateCountOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerStateOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerWindowOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "machine-iam-service",
        path = "machine-iam-service/server/iam/biam/webhook/circuit_breaker",
        configuration = OpenFeignMinTimeConfig.class)
public interface IBIamWebhookCircuitBreakerClient {

    @PostMapping("probe")
    int probe(@RequestBody @Validated BIamWebhookCircuitBreakerOperateInputDto inputDto);

    @PostMapping("open")
    int open(@RequestBody @Validated BIamWebhookCircuitBreakerOperateInputDto inputDto);

    @PostMapping("detail")
    BIamWebhookCircuitBreakerDetailOutputDto detail(@RequestBody @Validated IdRequest request);

    /**
     * 更新熔断策略阈值（带版本号校验）
     */
    @PostMapping("update_policy")
    int updatePolicy(@RequestBody @Validated BIamWebhookCircuitBreakerPolicyUpdateInputDto inputDto);

    @PostMapping("window")
    BIamWebhookCircuitBreakerWindowOutputDto window(@RequestBody @Validated IdRequest request);

    /**
     * 熔断器当前状态（投递前校验用，轻量）
     */
    @PostMapping("state")
    BIamWebhookCircuitBreakerStateOutputDto state(@RequestBody @Validated IdRequest request);

    /**
     * 上报一次投递结果，推进熔断状态机
     */
    @PostMapping("record_result")
    int recordResult(@RequestBody @Validated BIamWebhookCircuitBreakerResultInputDto inputDto);

    @GetMapping("state_count")
    BIamWebhookCircuitBreakerStateCountOutputDto stateCount();

}