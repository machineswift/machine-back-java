package com.machine.client.iam.biam.webhook.dto.input;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookDeliveryTaskStatisticsInputDto {

    @NotNull(message = "开始时间不能为空")
    @Schema(description = "开始时间（毫秒时间戳）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long startTime;

    @NotNull(message = "结束时间不能为空")
    @Schema(description = "结束时间（毫秒时间戳）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long endTime;

    @Schema(description = "Webhook 接收端ID")
    private String webhookEndpointId;

    @Schema(description = "事件编码")
    private String eventCode;
}
