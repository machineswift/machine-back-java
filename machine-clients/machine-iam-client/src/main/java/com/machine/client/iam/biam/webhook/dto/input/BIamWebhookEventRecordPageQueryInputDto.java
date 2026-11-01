package com.machine.client.iam.biam.webhook.dto.input;

import com.machine.sdk.base.model.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BIamWebhookEventRecordPageQueryInputDto extends PageRequest {

    @Schema(description = "事件编码")
    private String eventCode;

    @Schema(description = "业务事件唯一标识（精确匹配）")
    private String eventKey;

    @Schema(description = "链路追踪Id")
    private String traceId;

    @Schema(description = "事件发生开始时间")
    private Long eventStartTime;

    @Schema(description = "事件发生结束时间")
    private Long eventEndTime;

}
