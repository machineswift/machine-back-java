package com.machine.client.iam.biam.webhook.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookEventRecordListOutputDto {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "事件编码")
    private String eventCode;

    @Schema(description = "业务事件唯一标识")
    private String eventKey;

    @Schema(description = "原始 MQ 消息Id")
    private String messageId;

    @Schema(description = "链路追踪Id")
    private String traceId;

    @Schema(description = "事件发生的时间")
    private Long eventTime;

    @Schema(description = "创建时间（Unix 时间戳）")
    private Long createTime;

}
