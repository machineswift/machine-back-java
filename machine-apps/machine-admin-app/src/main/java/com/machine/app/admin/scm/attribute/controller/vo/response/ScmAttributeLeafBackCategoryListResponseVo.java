package com.machine.app.admin.scm.attribute.controller.vo.response;

import com.machine.sdk.base.envm.scm.category.ScmAttributeInputTypeEnum;
import com.machine.sdk.base.envm.scm.category.ScmAttributeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 叶子节点关联的属性
 */
@Data
@Schema
@NoArgsConstructor
public class ScmAttributeLeafBackCategoryListResponseVo {

    @Schema(description = "属性ID")
    private String attributeId;

    @Schema(description = "属性编码")
    private String code;

    @Schema(description = "属性名称")
    private String name;

    @Schema(description = "属性类型")
    private ScmAttributeTypeEnum attributeType;

    @Schema(description = "输入方式")
    private ScmAttributeInputTypeEnum inputType;

    @Schema(description = "是否多选")
    private Boolean multipleFlag;

    @Schema(description = "该类目下是否必填（生效值）")
    private Boolean requiredFlag;

    @Schema(description = "该类目下是否展示（生效值）")
    private Boolean displayFlag;

    @Schema(description = "该类目下是否可搜索（生效值）")
    private Boolean searchableFlag;

    @Schema(description = "排序，sort值大的排序靠前")
    private Long sort;

    @Schema(description = "扩展特性JSON")
    private String features;

    @Schema(description = "命中的后台分类ID（距离叶子最近的一级）")
    private String backCategoryId;

    @Schema(description = "来源属性分组ID（属性直接关联后台分类时为空）")
    private String groupId;

    @Schema(description = "来源属性分组名称（属性直接关联后台分类时为空）")
    private String groupName;

    @Schema(description = "属性分组在该后台分类下的排序")
    private Long groupSort;
}
