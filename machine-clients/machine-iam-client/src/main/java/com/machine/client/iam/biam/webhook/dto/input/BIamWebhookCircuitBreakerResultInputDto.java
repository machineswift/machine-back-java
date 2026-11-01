package com.machine.client.iam.biam.webhook.dto.input;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BIamWebhookCircuitBreakerResultInputDto {

    @NotBlank(message = "接收端Id不能为空")
    @Schema(description = "Webhook 接收端Id")
    private String webhookEndpointId;

    @NotNull(message = "投递结果不能为空")
    @Schema(description = "本次投递是否成功")
    private Boolean success;

    @Schema(description = "失败原因")
    private String reason;
}
