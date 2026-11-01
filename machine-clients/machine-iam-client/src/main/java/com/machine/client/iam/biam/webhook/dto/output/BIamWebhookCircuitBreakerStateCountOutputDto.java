package com.machine.client.iam.biam.webhook.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookCircuitBreakerStateCountOutputDto {

    @Schema(description = "熔断状态为 OPEN 的接收端数")
    private Long openCount;

    @Schema(description = "熔断状态为 HALF_OPEN 的接收端数")
    private Long halfOpenCount;
}
