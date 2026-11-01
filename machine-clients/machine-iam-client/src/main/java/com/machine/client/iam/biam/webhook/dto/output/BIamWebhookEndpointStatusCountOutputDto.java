package com.machine.client.iam.biam.webhook.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookEndpointStatusCountOutputDto {

    @Schema(description = "已启用接收端数")
    private Long enabledCount;

    @Schema(description = "已禁用接收端数")
    private Long disabledCount;

    @Schema(description = "人工暂停投递的接收端数")
    private Long pausedCount;
}
