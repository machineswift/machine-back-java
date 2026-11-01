package com.machine.app.iam.biam.webhook.business;

import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventCreateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventPageQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventUpdateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventUpdateStatusRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEventDetailResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEventListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

public interface IBIamWebhookEventBusiness {

    String create(BIamWebhookEventCreateRequestVo request);

    void delete(IdRequest request);

    void update(BIamWebhookEventUpdateRequestVo request);

    void updateStatus(BIamWebhookEventUpdateStatusRequestVo request);

    BIamWebhookEventDetailResponseVo detail(IdRequest request);

    PageResponse<BIamWebhookEventListResponseVo> pageExpand(BIamWebhookEventPageQueryRequestVo query);
}
