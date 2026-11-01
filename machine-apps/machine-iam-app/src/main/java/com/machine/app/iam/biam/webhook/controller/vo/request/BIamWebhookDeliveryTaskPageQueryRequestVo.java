package com.machine.app.iam.biam.webhook.controller.vo.request;

import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryTaskStatusEnum;
import com.machine.sdk.base.model.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BIamWebhookDeliveryTaskPageQueryRequestVo extends PageRequest {

    @Schema(description = "Webhook 接收端ID")
    private String webhookEndpointId;

    @Schema(description = "事件编码")
    private String eventCode;

    @Schema(description = "业务事件唯一标识")
    private String eventKey;

    @Schema(description = "投递任务状态")
    private BIamWebhookDeliveryTaskStatusEnum status;

    @Schema(description = "创建开始时间")
    private Long createStartTime;

    @Schema(description = "创建结束时间")
    private Long createEndTime;

}
