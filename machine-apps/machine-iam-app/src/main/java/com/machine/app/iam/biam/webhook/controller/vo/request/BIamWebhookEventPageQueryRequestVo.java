package com.machine.app.iam.biam.webhook.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.model.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Schema
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BIamWebhookEventPageQueryRequestVo extends PageRequest {

    @Schema(description = "事件分类ID集合")
    private Set<String> categoryIdSet;

    @Schema(description = "事件编码（模糊查询）")
    private String code;

    @Schema(description = "事件名称（模糊查询）")
    private String name;

    @Schema(description = "状态")
    private StatusEnum status;

    @Schema(description = "创建开始时间")
    private Long createStartTime;

    @Schema(description = "创建结束时间")
    private Long createEndTime;

}
