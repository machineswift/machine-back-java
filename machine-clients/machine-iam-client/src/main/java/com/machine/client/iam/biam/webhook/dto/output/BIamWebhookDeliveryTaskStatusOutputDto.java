package com.machine.client.iam.biam.webhook.dto.output;

import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryTaskStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 投递任务状态（投递前校验用，轻量）
 */
@Data
public class BIamWebhookDeliveryTaskStatusOutputDto {

    @Schema(description = "投递任务Id")
    private String id;

    @Schema(description = "投递任务状态")
    private BIamWebhookDeliveryTaskStatusEnum status;

    @Schema(description = "已执行的投递次数，用于识别过期的投递消息")
    private Integer attemptCount;
}
