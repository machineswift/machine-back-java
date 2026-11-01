package com.machine.app.iam.biam.webhook.controller.vo.response;

import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryTaskStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookDeliveryTaskListResponseVo {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "事件记录ID")
    private String eventRecordId;

    @Schema(description = "事件编码")
    private String eventCode;

    @Schema(description = "业务事件唯一标识")
    private String eventKey;

    @Schema(description = "Webhook 接收端ID")
    private String webhookEndpointId;

    @Schema(description = "Webhook 接收端名称")
    private String webhookEndpointName;

    @Schema(description = "投递任务状态")
    private BIamWebhookDeliveryTaskStatusEnum status;

    @Schema(description = "已执行的 HTTP 请求次数")
    private Integer attemptCount;

    @Schema(description = "最近一次投递时间（Unix 时间戳）")
    private Long lastAttemptTime;

    @Schema(description = "投递成功时间（Unix 时间戳）")
    private Long successTime;

    @Schema(description = "下次重试时间（Unix 时间戳），仅待投递任务有值")
    private Long nextRetryTime;

    @Schema(description = "创建人ID")
    private String createBy;

    @Schema(description = "创建人姓名")
    private String createName;

    @Schema(description = "创建时间（Unix 时间戳）")
    private Long createTime;

    @Schema(description = "操作人ID")
    private String updateBy;

    @Schema(description = "操作人姓名")
    private String updateName;

    @Schema(description = "更新时间（Unix 时间戳）")
    private Long updateTime;
}
