package com.machine.client.iam.biam.webhook.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class BIamWebhookEventRecordOutputDto {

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

    @Schema(description = "事件载荷快照")
    private Object payload;
}
