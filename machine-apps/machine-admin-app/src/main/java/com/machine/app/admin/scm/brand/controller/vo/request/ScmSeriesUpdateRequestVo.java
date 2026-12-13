package com.machine.app.admin.scm.brand.controller.vo.request;

import com.machine.app.admin.scm.brand.controller.vo.ScmSeriesBackCategoryItemVo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmSeriesUpdateRequestVo {

    @NotBlank(message = "ID不能为空")
    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @NotBlank(message = "名称不能为空")
    @Size(max = 64, message = "名称长度不能超过64")
    @Schema(description = "名称，同一品牌下唯一", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotNull(message = "排序不能为空")
    @Schema(description = "排序，sort值大的排序靠前", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long sort;

    @Valid
    @Schema(description = "关联的后台分类列表（全量替换）：null 表示不修改，空列表表示清空关联")
    private List<ScmSeriesBackCategoryItemVo> backCategoryItemList;

    @Schema(description = "扩展特性JSON")
    private String features;
}
