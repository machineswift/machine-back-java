package com.machine.app.admin.scm.attribute.controller.vo.request;

import com.machine.sdk.base.envm.scm.category.ScmAttributeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class ScmAttributeQueryLeafBackCategoryRequestVo {

    @NotBlank(message = "后台分类ID不能为空")
    @Schema(description = "后台分类ID（叶子节点）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String backCategoryId;

    @Schema(description = "属性类型，不传表示查询全部")
    private ScmAttributeTypeEnum attributeType;
}
