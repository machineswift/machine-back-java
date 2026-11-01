package com.machine.app.iam.biam.webhook.business;

import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookMonitorOverviewQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookMonitorOverviewResponseVo;

public interface IBIamWebhookMonitorOverviewBusiness {

    BIamWebhookMonitorOverviewResponseVo overview(BIamWebhookMonitorOverviewQueryRequestVo query);

}
