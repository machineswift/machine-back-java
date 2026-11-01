package com.machine.client.iam.biam.webhook.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookCircuitBreakerWindowOutputDto {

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
