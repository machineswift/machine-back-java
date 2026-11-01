package com.machine.app.iam.biam.webhook.business;

import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookMonitorTrendQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookMonitorTrendResponseVo;

public interface IBIamWebhookMonitorTrendBusiness {

    BIamWebhookMonitorTrendResponseVo trend(BIamWebhookMonitorTrendQueryRequestVo query);

}
