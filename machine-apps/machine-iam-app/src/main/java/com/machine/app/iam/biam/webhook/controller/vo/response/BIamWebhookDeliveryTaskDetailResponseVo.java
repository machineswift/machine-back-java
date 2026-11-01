package com.machine.app.iam.biam.webhook.controller.vo.response;

import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptResultEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptTypeEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryTaskStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookDeliveryTaskDetailResponseVo {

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

    @Schema(description = "投递事件载荷快照（取自事件记录，JSON）")
    private Object payload;

    @Schema(description = "事件发生时间（Unix 时间戳）")
    private Long eventTime;

    @Schema(description = "链路追踪ID")
    private String traceId;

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

    @Schema(description = "投递执行记录集合")
    private List<Attempt> attemptList;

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

    @Data
    @Schema
    @NoArgsConstructor
    public static class Attempt {

        @Schema(description = "执行记录ID")
        private String id;

        @Schema(description = "执行序号，从1开始递增")
        private Integer attemptNo;

        @Schema(description = "执行类型（BIamWebhookDeliveryAttemptTypeEnum）")
        private BIamWebhookDeliveryAttemptTypeEnum attemptType;

        @Schema(description = "执行结果（BIamWebhookDeliveryAttemptResultEnum）")
        private BIamWebhookDeliveryAttemptResultEnum result;

        @Schema(description = "请求发起时间（Unix 时间戳）")
        private Long requestTime;

        @Schema(description = "请求唯一标识")
        private String requestId;

        @Schema(description = "链路追踪ID")
        private String traceId;

        @Schema(description = "响应接收时间（Unix 时间戳）")
        private Long responseTime;

        @Schema(description = "单次 HTTP 请求耗时（毫秒）")
        private Long durationMs;

        @Schema(description = "HTTP 响应状态码")
        private Integer responseStatus;

        @Schema(description = "响应体")
        private String responseBody;

        @Schema(description = "错误信息")
        private String errorMessage;
    }
}
