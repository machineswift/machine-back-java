package com.machine.client.scm.brand.dto.input;

import com.machine.client.scm.brand.dto.ScmBrandConfigBackCategoryItemDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmBrandConfigUpdateBackCategoryInputDto {

    @NotBlank(message = "品牌ID不能为空")
    @Schema(description = "品牌ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String brandId;

    @Valid
    @NotNull(message = "后台分类列表不能为空")
    @Schema(description = "后台分类配置列表（全量替换，传空列表表示清空关联）",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ScmBrandConfigBackCategoryItemDto> backCategoryItemList;
}
