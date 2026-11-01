package com.machine.app.xxljob.job.webhook;

import com.machine.client.iam.biam.webhook.IBIamWebhookDeliveryTaskClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskRepairInputDto;
import com.machine.sdk.base.context.AppContextHolder;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.machine.sdk.base.constant.ContextConstant.SYSTEM_USER_ID;

/**
 * Webhook 投递任务补偿：修复消息丢失或长时间无进展的待投递任务
 */
@Slf4j
@Component
public class WebhookDeliveryRepairXxJob {

    private static final int DEFAULT_LIMIT = 200;

    @Autowired
    private IBIamWebhookDeliveryTaskClient webhookDeliveryTaskClient;

    @XxlJob("WebhookDeliveryRepairJobHandler")
    public void webhookDeliveryRepairJobHandler() {
        AppContextHolder.getContext().setUserId(SYSTEM_USER_ID);
        XxlJobHelper.log("XXL-JOB, Webhook投递任务补偿开始");

        BIamWebhookDeliveryTaskRepairInputDto inputDto = new BIamWebhookDeliveryTaskRepairInputDto();
        inputDto.setLimit(DEFAULT_LIMIT);
        int repaired = webhookDeliveryTaskClient.repairStuck(inputDto);

        XxlJobHelper.log("XXL-JOB, Webhook投递任务补偿结束，修复数量=" + repaired);
        AppContextHolder.getContext().clear();
    }

}
