package com.machine.client.iam.biam.webhook.dto.output;

import com.machine.sdk.base.envm.biam.webhook.BIamWebhookCircuitBreakerStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookCircuitBreakerDetailOutputDto {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "Webhook 接收端ID")
    private String webhookEndpointId;

    @Schema(description = "熔断状态")
    private BIamWebhookCircuitBreakerStateEnum circuitState;

    @Schema(description = "熔断器版本号")
    private Long version;

    @Schema(description = "最近一次进入 OPEN 的时间（毫秒时间戳）")
    private Long openedAt;

    @Schema(description = "熔断次数")
    private Integer openCount;

    @Schema(description = "连续失败次数")
    private Integer consecutiveFailures;

    @Schema(description = "最近失败时间（毫秒时间戳）")
    private Long lastFailureTime;

    @Schema(description = "最近失败原因")
    private String lastFailureReason;

    @Schema(description = "熔断策略")
    private Policy policy;

    @Data
    @Schema
    @NoArgsConstructor
    public static class Policy {

        @Schema(description = "连续失败阈值")
        private Integer failureThreshold;

        @Schema(description = "失败率阈值（%）")
        private BigDecimal failureRateThreshold;

        @Schema(description = "触发失败率判断的最小请求数")
        private Integer minimumRequestCount;

        @Schema(description = "失败率统计窗口（秒）")
        private Integer failureWindowSeconds;

        @Schema(description = "OPEN 状态持续时间（秒）")
        private Integer openDurationSeconds;

        @Schema(description = "HALF_OPEN 允许的最大探测请求数")
        private Integer halfOpenMaxCalls;

        @Schema(description = "HALF_OPEN 恢复为 CLOSED 所需连续成功数")
        private Integer halfOpenSuccessThreshold;

        @Schema(description = "HALF_OPEN 重新进入 OPEN 的失败阈值")
        private Integer halfOpenFailureThreshold;
    }
}