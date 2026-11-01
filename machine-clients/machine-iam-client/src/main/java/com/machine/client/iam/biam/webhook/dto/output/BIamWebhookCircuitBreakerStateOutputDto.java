package com.machine.client.iam.biam.webhook.dto.output;

import com.machine.sdk.base.envm.biam.webhook.BIamWebhookCircuitBreakerStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 熔断器当前状态（投递前校验用，轻量）
 */
@Data
public class BIamWebhookCircuitBreakerStateOutputDto {

    @Schema(description = "生效中的熔断状态")
    private BIamWebhookCircuitBreakerStateEnum circuitState;

    @Schema(description = "本次是否允许投递（OPEN 且未到冷却时间时为 false）")
    private Boolean allowDelivery;

    @Schema(description = "建议延后投递的毫秒数：OPEN 冷却剩余时间、半开探测配额已满时的最小退避，允许投递时为 0")
    private Long retryAfterMillis;
}
