package com.machine.client.iam.biam.webhook.dto.input;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BIamWebhookEventRecordCreateInputDto {

    @NotBlank(message = "事件编码不能为空")
    @Schema(description = "事件编码（EventTypeEnum）")
    private String eventCode;

    @NotBlank(message = "事件幂等键不能为空")
    @Schema(description = "业务事件唯一标识，投递幂等键")
    private String eventKey;

    @NotBlank(message = "消息Id不能为空")
    @Schema(description = "原始 MQ 消息Id")
    private String messageId;

    @Schema(description = "链路追踪Id")
    private String traceId;

    @NotNull(message = "事件发生的时间不能为空")
    @Schema(description = "事件发生的时间")
    private Long eventTime;

    @NotNull(message = "数据不能为空")
    @Schema(description = "事件载荷快照")
    private Object payload;
}
