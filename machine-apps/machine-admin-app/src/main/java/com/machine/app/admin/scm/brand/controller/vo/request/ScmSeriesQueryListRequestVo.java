package com.machine.app.admin.scm.brand.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Schema
@NoArgsConstructor
public class ScmSeriesQueryListRequestVo {

    @NotBlank(message = "品牌ID不能为空")
    @Schema(description = "品牌ID，系列归属品牌", requiredMode = Schema.RequiredMode.REQUIRED)
    private String brandId;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称（模糊）")
    private String name;

    @Schema(description = "关联的后台分类ID集合")
    private Set<String> backCategoryIdSet;

    @Schema(description = "状态（StatusEnum）")
    private StatusEnum status;
}
