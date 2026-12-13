package com.machine.app.admin.scm.attribute.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Schema
@NoArgsConstructor
public class ScmAttributeValueListByAttributeRequestVo {

    @NotBlank(message = "属性ID不能为空")
    @Schema(description = "属性ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String attributeId;

    @Schema(description = "后台分类ID集合，命中该分类及其所有下级分类关联的属性值（任意层级）")
    private Set<String> backCategoryIdSet;

    @Schema(description = "编码，模糊匹配")
    private String code;

    @Schema(description = "名称，模糊匹配")
    private String name;

    @Schema(description = "实际值，模糊匹配")
    private String value;
}
