package com.machine.app.iam.biam.webhook.business;

import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookMonitorEndpointPageQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookMonitorEndpointListResponseVo;
import com.machine.sdk.base.model.response.PageResponse;

public interface IBIamWebhookMonitorBusiness {

    PageResponse<BIamWebhookMonitorEndpointListResponseVo> endpointPageExpand(BIamWebhookMonitorEndpointPageQueryRequestVo query);
}