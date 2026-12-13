package com.machine.client.search.brand.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 品牌搜索文档（索引文档结构 = 接口出参结构）
 */
@Data
@Schema
@NoArgsConstructor
public class BrandSearchDocOutputDto {

    @Schema(description = "品牌ID（索引主键）")
    private String brandId;

    @Schema(description = "主数据域")
    private BrandSearchDataDocOutputDto data;

    @Schema(description = "SCM 配置域")
    private BrandSearchScmDocOutputDto scm;

}
