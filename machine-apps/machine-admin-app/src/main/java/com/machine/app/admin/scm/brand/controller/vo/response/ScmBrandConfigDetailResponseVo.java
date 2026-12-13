package com.machine.app.admin.scm.brand.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmBrandConfigDetailResponseVo {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "品牌ID")
    private String brandId;

    @Schema(description = "品牌编码")
    private String code;

    @Schema(description = "品牌名称")
    private String name;

    @Schema(description = "品牌名称拼音全拼")
    private String namePinyinFull;

    @Schema(description = "品牌名称拼音首字母")
    private String namePinyinInitial;

    @Schema(description = "SCM侧状态")
    private StatusEnum status;

    @Schema(description = "关联的后台类目与品牌配置列表")
    private List<BackCategoryBrandRelationItem> backCategoryItemList;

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
    public static class BackCategoryBrandRelationItem {

        @Schema(description = "关联ID")
        private String id;

        @Schema(description = "后台类目ID")
        private String backCategoryId;

        @Schema(description = "冗余后台分类编码")
        private String backCategoryCode;

        @Schema(description = "后台分类全称")
        private String backCategoryFullName;

        @Schema(description = "状态（StatusEnum）")
        private StatusEnum status;

        @Schema(description = "该类目下品牌是否必填")
        private Boolean requiredFlag;

        @Schema(description = "该类目下是否展示")
        private Boolean displayFlag;

        @Schema(description = "该类目下是否可搜索")
        private Boolean searchableFlag;

        @Schema(description = "该类目下是否推荐")
        private Boolean recommendFlag;

        @Schema(description = "类目下品牌排序，sort值大的排序靠前")
        private Long sort;

        @Schema(description = "扩展特性JSON")
        private String features;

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
