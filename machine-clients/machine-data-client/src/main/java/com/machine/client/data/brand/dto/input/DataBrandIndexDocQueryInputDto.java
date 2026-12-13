package com.machine.client.data.brand.dto.input;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 品牌索引文档导出（keyset 游标翻页）
 */
@Data
@Schema
@NoArgsConstructor
public class DataBrandIndexDocQueryInputDto {

    @Schema(description = "游标：上一批最后一条的品牌ID，首次传空")
    private String cursorId;

    @Schema(description = "每批条数，默认 200")
    private Integer size = 200;

}
