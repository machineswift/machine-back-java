package com.machine.client.iam.biam.webhook.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookCircuitBreakerStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookMonitorEndpointOutputDto {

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

    @Schema(description = "统计窗口内 HTTP 请求数")
    private Long requestCount;

    @Schema(description = "统计窗口内成功请求数")
    private Long successCount;

    @Schema(description = "统计窗口内失败请求数（含超时）")
    private Long failureCount;

    @Schema(description = "统计窗口内失败率（%）")
    private BigDecimal failureRate;

    @Schema(description = "连续失败次数")
    private Integer consecutiveFailures;

    @Schema(description = "最近成功时间（毫秒时间戳）")
    private Long lastSuccessTime;

    @Schema(description = "最近失败时间（毫秒时间戳）")
    private Long lastFailureTime;

    @Schema(description = "最近失败原因")
    private String lastFailureReason;

    @Schema(description = "当前待处理任务数（PENDING）")
    private Long pendingTaskCount;

    @Schema(description = "最老待处理任务的创建时间（毫秒时间戳），无待处理任务时为空")
    private Long oldestPendingTime;

    @Schema(description = "当前已持续打开时长（秒），非 OPEN 状态为 0")
    private Long openDurationSeconds;

    @Schema(description = "预计允许探测时间（毫秒时间戳），非 OPEN 状态为空")
    private Long nextProbeTime;

    @Schema(description = "最近一次进入 OPEN 的时间（毫秒时间戳）")
    private Long openedAt;

    @Schema(description = "失败率统计窗口（秒），未生成熔断记录时取默认值")
    private Integer failureWindowSeconds;

    @Schema(description = "熔断策略中 OPEN 状态持续时间（秒）")
    private Integer circuitOpenDurationSeconds;

}
