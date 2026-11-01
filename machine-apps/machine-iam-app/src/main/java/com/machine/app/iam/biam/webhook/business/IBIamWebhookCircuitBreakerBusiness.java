package com.machine.app.iam.biam.webhook.business;

import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookCircuitBreakerOperateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookCircuitBreakerDetailResponseVo;
import com.machine.sdk.base.model.request.IdRequest;

public interface IBIamWebhookCircuitBreakerBusiness {

    void probe(BIamWebhookCircuitBreakerOperateRequestVo request);

    void open(BIamWebhookCircuitBreakerOperateRequestVo request);

    BIamWebhookCircuitBreakerDetailResponseVo detail(IdRequest request);

}