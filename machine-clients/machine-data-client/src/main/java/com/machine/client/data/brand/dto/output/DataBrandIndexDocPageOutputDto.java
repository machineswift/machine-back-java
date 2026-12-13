package com.machine.client.data.brand.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class DataBrandIndexDocPageOutputDto {

    @Schema(description = "本批数据")
    private List<DataBrandIndexDocOutputDto> records;

    @Schema(description = "下一批游标")
    private String nextCursorId;

    @Schema(description = "是否还有下一批")
    private Boolean hasMore;

}
