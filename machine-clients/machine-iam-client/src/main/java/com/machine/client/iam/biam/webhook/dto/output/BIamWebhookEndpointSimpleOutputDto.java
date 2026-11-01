package com.machine.client.iam.biam.webhook.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookEndpointSimpleOutputDto {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "接收端名称")
    private String name;
}
