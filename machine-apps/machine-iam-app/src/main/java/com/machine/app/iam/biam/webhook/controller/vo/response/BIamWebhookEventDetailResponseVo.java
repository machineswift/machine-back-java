package com.machine.app.iam.biam.webhook.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookEventDetailResponseVo {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "事件分类ID")
    private String categoryId;

    @Schema(description = "事件编码")
    private String code;

    @Schema(description = "事件名称")
    private String name;

    @Schema(description = "状态")
    private StatusEnum status;

    @Schema(description = "事件载荷结构定义（JSON）")
    private Object payloadSchema;

    @Schema(description = "排序")
    private Long sort;

    @Schema(description = "事件描述")
    private String description;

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
