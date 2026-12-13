package com.machine.app.admin.scm.attribute.controller.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class ScmAttributeValueBackCategoryItemResponseVo {

    @Schema(description = "后台分类ID")
    private String backCategoryId;

    @Schema(description = "后台分类编码")
    private String backCategoryCode;

    @Schema(description = "后台分类全称")
    private String backCategoryFullName;

    @Schema(description = "排序，sort值大的排序靠前")
    private Long sort;

    @Schema(description = "扩展特性JSON")
    private String features;
}
