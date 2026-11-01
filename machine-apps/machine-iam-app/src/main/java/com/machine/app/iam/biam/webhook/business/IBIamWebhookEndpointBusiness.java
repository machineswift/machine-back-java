package com.machine.app.iam.biam.webhook.business;

import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointCreateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointPageQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointUpdatePauseRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointUpdateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointUpdateStatusRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointUpdateSubscriptionRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEndpointDetailResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEndpointListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

public interface IBIamWebhookEndpointBusiness {

    String create(BIamWebhookEndpointCreateRequestVo request);

    void delete(IdRequest request);

    void update(BIamWebhookEndpointUpdateRequestVo request);

    void updateStatus(BIamWebhookEndpointUpdateStatusRequestVo request);

    void updatePause(BIamWebhookEndpointUpdatePauseRequestVo request);

    void updateSubscription(BIamWebhookEndpointUpdateSubscriptionRequestVo request);

    BIamWebhookEndpointDetailResponseVo detail(IdRequest request);

    PageResponse<BIamWebhookEndpointListResponseVo> pageExpand(BIamWebhookEndpointPageQueryRequestVo query);
}
