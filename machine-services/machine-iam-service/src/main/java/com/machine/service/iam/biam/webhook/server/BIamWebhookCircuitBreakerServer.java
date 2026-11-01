package com.machine.service.iam.biam.webhook.server;

import cn.hutool.json.JSONUtil;
import com.machine.client.iam.biam.webhook.IBIamWebhookCircuitBreakerClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerOperateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerPolicyUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerResultInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerStateCountOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerStateOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerWindowOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookCircuitBreakerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("server/iam/biam/webhook/circuit_breaker")
public class BIamWebhookCircuitBreakerServer implements IBIamWebhookCircuitBreakerClient {

    @Autowired
    private IBIamWebhookCircuitBreakerService webhookCircuitBreakerService;

    @Override
    @PostMapping("probe")
    public int probe(@RequestBody @Validated BIamWebhookCircuitBreakerOperateInputDto inputDto) {
        log.info("Webhook熔断提前探测，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookCircuitBreakerService.probe(inputDto);
    }

    @Override
    @PostMapping("open")
    public int open(@RequestBody @Validated BIamWebhookCircuitBreakerOperateInputDto inputDto) {
        log.info("Webhook熔断人工重新熔断，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookCircuitBreakerService.open(inputDto);
    }

    @Override
    @PostMapping("detail")
    public BIamWebhookCircuitBreakerDetailOutputDto detail(@RequestBody @Validated IdRequest request) {
        log.info("查询Webhook接收端熔断状态，request={}", JSONUtil.toJsonStr(request));
        return webhookCircuitBreakerService.detail(request);
    }

    @Override
    @PostMapping("update_policy")
    public int updatePolicy(@RequestBody @Validated BIamWebhookCircuitBreakerPolicyUpdateInputDto inputDto) {
        log.info("更新Webhook熔断策略，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookCircuitBreakerService.updatePolicy(inputDto);
    }

    @Override
    @PostMapping("window")
    public BIamWebhookCircuitBreakerWindowOutputDto window(@RequestBody @Validated IdRequest request) {
        log.info("查询Webhook接收端熔断失败窗口，request={}", JSONUtil.toJsonStr(request));
        return webhookCircuitBreakerService.window(request);
    }

    @Override
    @PostMapping("state")
    public BIamWebhookCircuitBreakerStateOutputDto state(@RequestBody @Validated IdRequest request) {
        return webhookCircuitBreakerService.state(request);
    }

    @Override
    @PostMapping("record_result")
    public int recordResult(@RequestBody @Validated BIamWebhookCircuitBreakerResultInputDto inputDto) {
        return webhookCircuitBreakerService.recordResult(inputDto);
    }

    @Override
    @GetMapping("state_count")
    public BIamWebhookCircuitBreakerStateCountOutputDto stateCount() {
        return webhookCircuitBreakerService.stateCount();
    }

}