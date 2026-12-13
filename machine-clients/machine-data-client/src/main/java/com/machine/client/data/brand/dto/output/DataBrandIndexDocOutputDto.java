package com.machine.client.data.brand.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * 品牌索引文档 - 主数据域快照（用于索引同步与全量重建）
 */
@Data
@Schema
@NoArgsConstructor
public class DataBrandIndexDocOutputDto {

    @Schema(description = "品牌ID")
    private String brandId;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "英文名称")
    private String nameEn;

    @Schema(description = "拼音全拼")
    private String namePinyinFull;

    @Schema(description = "拼音首字母")
    private String namePinyinInitial;

    @Schema(description = "状态（StatusEnum）")
    private String status;

    @Schema(description = "排序")
    private Long sort;

    @Schema(description = "LOGO 附件ID")
    private String logoAttachmentId;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "直接关联的品牌分类ID集合")
    private Set<String> categoryIds;

    @Schema(description = "品牌分类路径ID集合（自身+全部祖先）")
    private Set<String> categoryPathIds;

    @Schema(description = "是否未分配分类")
    private Boolean unassignedCategory;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建时间")
    private Long createTime;

    @Schema(description = "修改人")
    private String updateBy;

    @Schema(description = "修改时间")
    private Long updateTime;

}
