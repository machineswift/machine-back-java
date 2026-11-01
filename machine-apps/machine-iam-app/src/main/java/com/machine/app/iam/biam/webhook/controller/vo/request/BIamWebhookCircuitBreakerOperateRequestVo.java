package com.machine.app.iam.biam.webhook.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 熔断运维操作统一入参：提前探测、人工重新熔断。
 * 目标状态由操作类型决定，调用方无需传 expectedState。
 */
@Data
@Schema
@NoArgsConstructor
public class BIamWebhookCircuitBreakerOperateRequestVo {

    @NotBlank(message = "接收端ID不能为空")
    @Schema(description = "Webhook 接收端ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String webhookEndpointId;

    @NotBlank(message = "操作原因不能为空")
    @Size(max = 512, message = "操作原因长度不能超过512")
    @Schema(description = "操作原因", requiredMode = Schema.RequiredMode.REQUIRED)
    private String reason;

    @NotNull(message = "预期版本号不能为空")
    @Schema(description = "预期熔断器版本号，用于乐观锁校验", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long expectedVersion;
}
