package com.machine.app.admin.scm.product.controller.vo.response;

import com.machine.app.admin.scm.product.controller.vo.ScmAttributeValueItemVo;
import com.machine.client.scm.product.dto.ScmMediaItemDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmSpuDetailResponseVo {

    @Schema(description = "SPU ID")
    private String id;

    @Schema(description = "类目ID")
    private String categoryId;

    @Schema(description = "后台分类全称")
    private String categoryFullName;

    @Schema(description = "品牌ID")
    private String brandId;

    @Schema(description = "品牌名称")
    private String brandName;

    @Schema(description = "商品系列ID")
    private String seriesId;

    @Schema(description = "商品系列编码")
    private String seriesCode;

    @Schema(description = "商品系列名称")
    private String seriesName;

    @Schema(description = "SPU编码")
    private String code;

    @Schema(description = "SPU名称")
    private String name;

    @Schema(description = "状态")
    private StatusEnum status;

    @Schema(description = "审核状态")
    private PceAuditStatusEnum auditStatus;

    @Schema(description = "排序")
    private Long sort;

    @Schema(description = "关键属性值")
    private List<ScmAttributeValueItemVo> attributeValueList;

    @Schema(description = "媒体信息")
    private List<ScmMediaItemDto> mediaList;

    @Schema(description = "扩展特性")
    private String features;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建人姓名")
    private String createName;

    @Schema(description = "创建时间")
    private Long createTime;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "更新人姓名")
    private String updateName;

    @Schema(description = "更新时间")
    private Long updateTime;
}
