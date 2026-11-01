package com.machine.app.admin.scm.brand.controller.vo.request;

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
public class ScmBrandConfigUpdateBackCategoryRequestVo {

    @NotBlank(message = "品牌ID不能为空")
    @Schema(description = "品牌ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String brandId;

    @Valid
    @NotNull(message = "后台分类列表不能为空")
    @Schema(description = "后台分类配置列表（全量替换，传空列表表示清空关联）", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<BackCategoryItem> backCategoryItemList;

    @Data
    @Schema
    @NoArgsConstructor
    public static class BackCategoryItem {

        @NotBlank(message = "后台分类ID不能为空")
        @Schema(description = "后台分类ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private String backCategoryId;

        @NotNull(message = "是否必填不能为空")
        @Schema(description = "该品牌在此分类下是否必填", requiredMode = Schema.RequiredMode.REQUIRED)
        private Boolean requiredFlag;

        @NotNull(message = "是否展示不能为空")
        @Schema(description = "该品牌在此分类下是否展示", requiredMode = Schema.RequiredMode.REQUIRED)
        private Boolean displayFlag;

        @NotNull(message = "是否可搜索不能为空")
        @Schema(description = "该品牌在此分类下是否可搜索", requiredMode = Schema.RequiredMode.REQUIRED)
        private Boolean searchableFlag;

        @NotNull(message = "是否推荐不能为空")
        @Schema(description = "该品牌在此分类下是否推荐", requiredMode = Schema.RequiredMode.REQUIRED)
        private Boolean recommendFlag;

        @NotNull(message = "排序不能为空")
        @Schema(description = "分类下品牌排序，sort值大的排序靠前", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long sort;

        @Schema(description = "扩展特性JSON")
        private String features;
    }
}
