package com.machine.client.iam.biam.webhook.dto.input;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookDeliveryAttemptStatisticsInputDto {

    @NotNull(message = "开始时间不能为空")
    @Schema(description = "开始时间（毫秒时间戳）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long startTime;

    @NotNull(message = "结束时间不能为空")
    @Schema(description = "结束时间（毫秒时间戳）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long endTime;

    @NotEmpty(message = "接收端ID集合不能为空")
    @Schema(description = "Webhook 接收端ID集合", requiredMode = Schema.RequiredMode.REQUIRED)
    private Set<String> webhookEndpointIdSet;

}
