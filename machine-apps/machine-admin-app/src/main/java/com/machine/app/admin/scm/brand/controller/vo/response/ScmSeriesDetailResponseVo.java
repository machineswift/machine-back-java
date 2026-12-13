package com.machine.app.admin.scm.brand.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmSeriesDetailResponseVo {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "品牌ID，系列归属品牌")
    private String brandId;

    @Schema(description = "品牌编码")
    private String brandCode;

    @Schema(description = "品牌名称")
    private String brandName;

    @Schema(description = "编码，平台内唯一")
    private String code;

    @Schema(description = "名称，同一品牌下唯一")
    private String name;

    @Schema(description = "状态（StatusEnum）")
    private StatusEnum status;

    @Schema(description = "排序，sort值大的排序靠前")
    private Long sort;

    @Schema(description = "系列与后台分类关系列表")
    private List<BackCategorySeriesRelationItem> backCategoryItemList;

    @Schema(description = "扩展特性JSON")
    private String features;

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

    @Data
    @Schema
    @NoArgsConstructor
    public static class BackCategorySeriesRelationItem {

        @Schema(description = "关联ID")
        private String id;

        @Schema(description = "后台分类ID")
        private String backCategoryId;

        @Schema(description = "冗余后台分类编码")
        private String backCategoryCode;

        @Schema(description = "后台分类全称")
        private String backCategoryFullName;

        @Schema(description = "分类在系列下的排序，sort值大的排序靠前")
        private Long sort;

        @Schema(description = "创建人ID")
        private String createBy;

        @Schema(description = "创建时间（Unix 时间戳）")
        private Long createTime;

        @Schema(description = "修改人ID")
        private String updateBy;

        @Schema(description = "更新时间（Unix 时间戳）")
        private Long updateTime;
    }
}
