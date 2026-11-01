package com.machine.app.iam.biam.webhook.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookEventUpdateRequestVo {

    @NotBlank(message = "id不能为空")
    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @NotBlank(message = "事件分类id不能为空")
    @Schema(description = "事件分类id", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryId;

    @NotBlank(message = "事件编码不能为空")
    @Schema(description = "事件编码，与平台事件编码保持一致（如 IAM_USER_CREATE）",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @NotBlank(message = "事件名称不能为空")
    @Schema(description = "事件名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "事件载荷结构定义（JSON）")
    private Object payloadSchema;

    @Schema(description = "排序")
    private Long sort;

    @Schema(description = "事件描述")
    private String description;
}
