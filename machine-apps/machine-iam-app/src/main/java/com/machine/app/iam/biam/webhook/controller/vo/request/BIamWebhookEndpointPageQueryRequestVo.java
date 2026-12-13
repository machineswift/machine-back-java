package com.machine.app.iam.biam.webhook.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.model.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BIamWebhookEndpointPageQueryRequestVo extends PageRequest {

    @Schema(description = "接收端编码")
    private String code;

    @Schema(description = "接收端名称（模糊查询）")
    private String name;

    @Schema(description = "状态")
    private StatusEnum status;

    @Schema(description = "是否人工暂停投递")
    private Boolean pauseFlag;

    @Schema(description = "关联 OAuth2 客户端ID")
    private String clientId;

    @Schema(description = "创建开始时间")
    private Long createStartTime;

    @Schema(description = "创建结束时间")
    private Long createEndTime;

}
