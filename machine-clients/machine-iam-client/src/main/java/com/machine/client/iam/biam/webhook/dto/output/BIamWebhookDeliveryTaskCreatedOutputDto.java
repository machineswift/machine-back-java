package com.machine.client.iam.biam.webhook.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 需要发起投递的任务：本次新建的任务，或已存在但从未投递过的任务（补发首投消息）
 */
@Data
public class BIamWebhookDeliveryTaskCreatedOutputDto {

    @Schema(description = "投递任务Id")
    private String id;

    @Schema(description = "Webhook 接收端Id")
    private String webhookEndpointId;
}
