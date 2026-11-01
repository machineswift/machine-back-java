package com.machine.client.iam.biam.webhook.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookEventSimpleOutputDto {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "事件编码")
    private String code;

    @Schema(description = "事件名称")
    private String name;
}
