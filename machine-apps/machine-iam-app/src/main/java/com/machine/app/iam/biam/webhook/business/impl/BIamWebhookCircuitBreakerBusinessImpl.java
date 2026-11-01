package com.machine.app.iam.biam.webhook.business.impl;

import cn.hutool.json.JSONUtil;
import com.machine.app.iam.biam.webhook.business.IBIamWebhookCircuitBreakerBusiness;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookCircuitBreakerOperateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookCircuitBreakerDetailResponseVo;
import com.machine.client.iam.biam.webhook.IBIamWebhookCircuitBreakerClient;
import com.machine.client.iam.biam.webhook.IBIamWebhookEndpointClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerOperateInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerWindowOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointDetailOutputDto;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookCircuitBreakerStateEnum;
import com.machine.sdk.base.exception.biam.BIamBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BIamWebhookCircuitBreakerBusinessImpl implements IBIamWebhookCircuitBreakerBusiness {

    @Autowired
    private IBIamWebhookCircuitBreakerClient webhookCircuitBreakerClient;

    @Autowired
    private IBIamWebhookEndpointClient webhookEndpointClient;

    @Override
    public void probe(BIamWebhookCircuitBreakerOperateRequestVo request) {
        webhookCircuitBreakerClient.probe(toInputDto(request));
    }

    @Override
    public void open(BIamWebhookCircuitBreakerOperateRequestVo request) {
        webhookCircuitBreakerClient.open(toInputDto(request));
    }

    @Override
    public BIamWebhookCircuitBreakerDetailResponseVo detail(IdRequest request) {
        BIamWebhookEndpointDetailOutputDto endpoint = webhookEndpointClient.detail(request);
        if (null == endpoint) {
            throw new BIamBusinessException("biam.webhookCircuitBreaker.business.detail.endpointNotExists",
                    "接收端不存在");
        }

        BIamWebhookCircuitBreakerDetailOutputDto circuitBreaker = webhookCircuitBreakerClient.detail(request);
        BIamWebhookCircuitBreakerWindowOutputDto window = webhookCircuitBreakerClient.window(request);

        BIamWebhookCircuitBreakerDetailResponseVo responseVo =
                new BIamWebhookCircuitBreakerDetailResponseVo();
        responseVo.setWebhookEndpointId(endpoint.getId());
        responseVo.setWebhookEndpointCode(endpoint.getCode());
        responseVo.setWebhookEndpointName(endpoint.getName());
        responseVo.setEndpointStatus(endpoint.getStatus());
        responseVo.setPauseFlag(endpoint.getPauseFlag());

        responseVo.setCircuitState(circuitBreaker.getCircuitState());
        responseVo.setVersion(circuitBreaker.getVersion());
        responseVo.setOpenedAt(circuitBreaker.getOpenedAt());
        responseVo.setOpenCount(circuitBreaker.getOpenCount());
        responseVo.setConsecutiveFailures(circuitBreaker.getConsecutiveFailures());
        responseVo.setLastFailureTime(circuitBreaker.getLastFailureTime());
        responseVo.setLastFailureReason(circuitBreaker.getLastFailureReason());

        if (null != circuitBreaker.getPolicy()) {
            responseVo.setPolicy(JSONUtil.toBean(JSONUtil.toJsonStr(circuitBreaker.getPolicy()),
                    BIamWebhookCircuitBreakerDetailResponseVo.Policy.class));
        }
        if (null != window) {
            responseVo.setWindow(JSONUtil.toBean(JSONUtil.toJsonStr(window),
                    BIamWebhookCircuitBreakerDetailResponseVo.Window.class));
        }

        fillOpenDuration(responseVo);
        return responseVo;
    }

    /**
     * 打开时长与预计探测时间由当前状态和熔断策略推导，属于展示侧组装
     */
    private void fillOpenDuration(BIamWebhookCircuitBreakerDetailResponseVo responseVo) {
        Integer openDurationSeconds = null == responseVo.getPolicy()
                ? null : responseVo.getPolicy().getOpenDurationSeconds();
        if (BIamWebhookCircuitBreakerStateEnum.OPEN == responseVo.getCircuitState()
                && null != responseVo.getOpenedAt()
                && null != openDurationSeconds) {
            long now = System.currentTimeMillis();
            responseVo.setOpenDurationSeconds(Math.max(0L, (now - responseVo.getOpenedAt()) / 1000));
            responseVo.setNextProbeTime(responseVo.getOpenedAt() + openDurationSeconds * 1000L);
        } else {
            responseVo.setOpenDurationSeconds(0L);
        }
    }

    private BIamWebhookCircuitBreakerOperateInputDto toInputDto(BIamWebhookCircuitBreakerOperateRequestVo request) {
        return JSONUtil.toBean(JSONUtil.toJsonStr(request), BIamWebhookCircuitBreakerOperateInputDto.class);
    }

}