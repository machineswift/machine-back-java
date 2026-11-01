package com.machine.client.iam.biam.webhook.dto.input;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookCircuitBreakerPolicyUpdateInputDto {

    @NotBlank(message = "接收端ID不能为空")
    @Schema(description = "Webhook 接收端ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String webhookEndpointId;

    @NotNull(message = "预期版本号不能为空")
    @Schema(description = "预期熔断器版本号，用于乐观锁校验", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long expectedVersion;

    @NotNull(message = "连续失败阈值不能为空")
    @Min(value = 1, message = "连续失败阈值必须大于0")
    @Schema(description = "连续失败阈值，达到后进入 OPEN", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer failureThreshold;

    @NotNull(message = "失败率阈值不能为空")
    @DecimalMin(value = "0.00", message = "失败率阈值不能小于0")
    @DecimalMax(value = "100.00", message = "失败率阈值不能大于100")
    @Schema(description = "失败率阈值（%），窗口内失败率超过后进入 OPEN", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal failureRateThreshold;

    @NotNull(message = "最小请求数不能为空")
    @Min(value = 1, message = "最小请求数必须大于0")
    @Schema(description = "触发失败率判断的最小请求数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer minimumRequestCount;

    @NotNull(message = "失败率统计窗口不能为空")
    @Min(value = 1, message = "失败率统计窗口必须大于0秒")
    @Schema(description = "失败率统计窗口（秒）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer failureWindowSeconds;

    @NotNull(message = "OPEN 持续时间不能为空")
    @Min(value = 1, message = "OPEN 持续时间必须大于0秒")
    @Schema(description = "OPEN 状态持续时间（秒）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer openDurationSeconds;

    @NotNull(message = "半开最大探测数不能为空")
    @Min(value = 1, message = "半开最大探测数必须大于0")
    @Schema(description = "HALF_OPEN 状态下允许的最大并发探测请求数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer halfOpenMaxCalls;

    @NotNull(message = "半开成功阈值不能为空")
    @Min(value = 1, message = "半开成功阈值必须大于0")
    @Schema(description = "HALF_OPEN 探测成功数达到后恢复为 CLOSED", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer halfOpenSuccessThreshold;

    @NotNull(message = "半开失败阈值不能为空")
    @Min(value = 1, message = "半开失败阈值必须大于0")
    @Schema(description = "HALF_OPEN 探测失败数达到后回到 OPEN", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer halfOpenFailureThreshold;
}
