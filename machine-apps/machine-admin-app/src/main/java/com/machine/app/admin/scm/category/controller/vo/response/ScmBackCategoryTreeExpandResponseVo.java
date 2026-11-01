package com.machine.app.admin.scm.category.controller.vo.response;

import com.machine.sdk.base.model.tree.TreeNode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ScmBackCategoryTreeExpandResponseVo extends TreeNode<ScmBackCategoryTreeExpandResponseVo> {

    @Schema(description = "编码")
    private String code;

    @Schema(description = "关联的前台分类数")
    private Integer frontCategoryNumber;

    @Schema(description = "关联的后台分类数")
    private Integer backCategoryNumber;

    @Schema(description = "关联的属性分组数")
    private Integer attributeGroupNumber;

    @Schema(description = "关联的属性数量")
    private Integer attributeCount;

    @Schema(description = "关联的品牌数量")
    private Integer brandNumber;

    @Schema(description = "创建人姓名")
    private String createName;

    @Schema(description = "创建人ID")
    private String createBy;

    @Schema(description = "创建时间（Unix 时间戳）")
    private Long createTime;

    @Schema(description = "操作人姓名")
    private String updateName;

    @Schema(description = "操作人ID")
    private String updateBy;

    @Schema(description = "更新时间（Unix 时间戳）")
    private Long updateTime;
}
