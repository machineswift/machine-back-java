package com.machine.app.admin.scm.attribute.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmAttributeValueDetailResponseVo {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "属性ID")
    private String attributeId;

    @Schema(description = "属性值编码")
    private String code;

    @Schema(description = "属性值名称")
    private String name;

    @Schema(description = "属性值实际值")
    private String value;

    @Schema(description = "排序，sort值大的排序靠前")
    private Long sort;

    @Schema(description = "状态（StatusEnum）")
    private StatusEnum status;

    @Schema(description = "扩展特性JSON")
    private String features;

    @Schema(description = "关联的后台分类列表")
    private List<ScmAttributeValueBackCategoryItemResponseVo> backCategoryList;

    @Schema(description = "创建人ID")
    private String createBy;

    @Schema(description = "创建人姓名")
    private String createName;

    @Schema(description = "创建时间（Unix 时间戳）")
    private Long createTime;

    @Schema(description = "操作人ID")
    private String updateBy;

    @Schema(description = "操作人姓名")
    private String updateName;

    @Schema(description = "更新时间（Unix 时间戳）")
    private Long updateTime;
}
