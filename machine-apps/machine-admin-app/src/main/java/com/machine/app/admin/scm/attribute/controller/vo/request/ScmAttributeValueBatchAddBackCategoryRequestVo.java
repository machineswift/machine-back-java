package com.machine.app.admin.scm.attribute.controller.vo.request;

import com.machine.client.scm.attribute.dto.ScmAttributeValueBackCategoryItemDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmAttributeValueBatchAddBackCategoryRequestVo {

    @NotEmpty(message = "属性值ID列表不能为空")
    @Size(max = 200, message = "属性值数量不能超过200")
    @Schema(description = "属性值ID列表，必须属于同一属性", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> attributeValueIdList;

    @Valid
    @NotEmpty(message = "后台分类列表不能为空")
    @Size(max = 100, message = "后台分类数量不能超过100")
    @Schema(description = "要追加的后台分类列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ScmAttributeValueBackCategoryItemDto> backCategoryItemList;
}
