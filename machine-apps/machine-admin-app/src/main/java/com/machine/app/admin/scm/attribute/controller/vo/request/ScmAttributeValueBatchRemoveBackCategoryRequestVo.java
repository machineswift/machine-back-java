package com.machine.app.admin.scm.attribute.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmAttributeValueBatchRemoveBackCategoryRequestVo {

    @NotEmpty(message = "属性值ID列表不能为空")
    @Size(max = 200, message = "属性值数量不能超过200")
    @Schema(description = "属性值ID列表，必须属于同一属性", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> attributeValueIdList;

    @NotEmpty(message = "后台分类ID列表不能为空")
    @Size(max = 100, message = "后台分类数量不能超过100")
    @Schema(description = "要移除的后台分类ID列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> backCategoryIdList;
}
