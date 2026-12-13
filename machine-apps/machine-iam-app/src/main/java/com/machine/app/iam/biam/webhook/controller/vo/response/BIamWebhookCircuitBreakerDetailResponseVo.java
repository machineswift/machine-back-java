package com.machine.app.iam.biam.webhook.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookCircuitBreakerStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookCircuitBreakerDetailResponseVo {

    @Schema(description = "Webhook 接收端ID")
    private String webhookEndpointId;

    @Schema(description = "接收端编码")
    private String webhookEndpointCode;

    @Schema(description = "接收端名称")
    private String webhookEndpointName;

    @Schema(description = "接收端启用状态")
    private StatusEnum endpointStatus;

    @Schema(description = "是否人工暂停投递")
    private Boolean pauseFlag;

    @Schema(description = "熔断状态")
    private BIamWebhookCircuitBreakerStateEnum circuitState;

    @Schema(description = "熔断器版本号（状态版本），操作时作为 expectedVersion 回传")
    private Long version;

    @Schema(description = "最近一次进入 OPEN 的时间（毫秒时间戳）")
    private Long openedAt;

    @Schema(description = "当前已持续打开时长（秒），非 OPEN 状态为 0")
    private Long openDurationSeconds;

    @Schema(description = "预计允许探测时间（毫秒时间戳），非 OPEN 状态为空")
    private Long nextProbeTime;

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

    @Schema(description = "当前失败窗口统计，窗口长度取熔断器配置的失败统计窗口")
    private Window window;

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

        @Schema(description = "OPEN 状态持续时间（秒），到期后进入 HALF_OPEN")
        private Integer openDurationSeconds;

        @Schema(description = "HALF_OPEN 允许的最大探测请求数")
        private Integer halfOpenMaxCalls;

        @Schema(description = "HALF_OPEN 恢复为 CLOSED 所需连续成功数")
        private Integer halfOpenSuccessThreshold;

        @Schema(description = "HALF_OPEN 重新进入 OPEN 的失败阈值")
        private Integer halfOpenFailureThreshold;
    }

    @Data
    @Schema
    @NoArgsConstructor
    public static class Window {

        @Schema(description = "窗口时长（秒）")
        private Integer windowSeconds;

        @Schema(description = "窗口开始时间（毫秒时间戳）")
        private Long windowStartTime;

        @Schema(description = "窗口结束时间（毫秒时间戳）")
        private Long windowEndTime;

        @Schema(description = "窗口内已结束的请求数")
        private Long requestCount;

        @Schema(description = "窗口内成功请求数")
        private Long successCount;

        @Schema(description = "窗口内失败请求数（含超时）")
        private Long failureCount;

        @Schema(description = "窗口内超时请求数")
        private Long timeoutCount;

        @Schema(description = "窗口内失败率（%）")
        private BigDecimal failureRate;
    }
}
