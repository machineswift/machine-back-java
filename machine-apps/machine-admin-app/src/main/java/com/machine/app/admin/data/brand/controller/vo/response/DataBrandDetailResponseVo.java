package com.machine.app.admin.data.brand.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Schema
@NoArgsConstructor
public class DataBrandDetailResponseVo {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "父品牌ID")
    private String parentId;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "品牌全称（父品牌-子品牌）")
    private String fullName;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "拼音全拼")
    private String namePinyinFull;

    @Schema(description = "拼音首字母")
    private String namePinyinInitial;

    @Schema(description = "英文名称")
    private String nameEn;

    @Schema(description = "状态（StatusEnum）")
    private StatusEnum status;

    @Schema(description = "排序")
    private Long sort;

    @Schema(description = "LOGO 附件Id")
    private String logoAttachmentId;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "所属分类ID集合")
    private Set<String> categoryIdSet;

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


