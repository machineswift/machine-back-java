package com.machine.app.admin.scm.attribute.controller.vo.request;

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
public class ScmAttributeValueUpdateBackCategoryRequestVo {

    @NotBlank(message = "ID不能为空")
    @Schema(description = "属性值ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @Valid
    @NotNull(message = "后台分类列表不能为空")
    @Schema(description = "后台分类列表（全量替换，传空列表表示清空关联）", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<BackCategoryItem> backCategoryItemList;

    @Data
    @Schema
    @NoArgsConstructor
    public static class BackCategoryItem {

        @NotBlank(message = "后台分类ID不能为空")
        @Schema(description = "后台分类ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private String backCategoryId;

        @NotNull(message = "排序不能为空")
        @Schema(description = "类目下属性值排序，sort值大的排序靠前", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long sort;

        @Schema(description = "扩展特性JSON")
        private String features;
    }
}
