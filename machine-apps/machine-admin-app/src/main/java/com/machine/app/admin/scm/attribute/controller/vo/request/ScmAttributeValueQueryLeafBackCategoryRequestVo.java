package com.machine.app.admin.scm.attribute.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class ScmAttributeValueQueryLeafBackCategoryRequestVo {

    @NotBlank(message = "属性ID不能为空")
    @Schema(description = "属性ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String attributeId;

    @NotBlank(message = "后台分类ID不能为空")
    @Schema(description = "后台分类ID（叶子节点）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String backCategoryId;
}
