package com.machine.client.scm.brand.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * 品牌索引文档 - SCM 配置域快照（用于索引同步与全量重建）
 */
@Data
@Schema
@NoArgsConstructor
public class ScmBrandConfigIndexDocOutputDto {

    @Schema(description = "品牌配置ID")
    private String configId;

    @Schema(description = "品牌ID")
    private String brandId;

    @Schema(description = "SCM 侧状态（StatusEnum）")
    private String status;

    @Schema(description = "扩展特性JSON")
    private String features;

    @Schema(description = "直接关联的后台分类ID集合")
    private Set<String> backCategoryIds;

    @Schema(description = "后台分类路径ID集合（自身+全部祖先）")
    private Set<String> backCategoryPathIds;

    @Schema(description = "关联后台分类数量")
    private Integer backCategoryCount;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建时间")
    private Long createTime;

    @Schema(description = "修改人")
    private String updateBy;

    @Schema(description = "修改时间")
    private Long updateTime;

}
