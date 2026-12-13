package com.machine.app.admin.scm.brand.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class ScmSeriesSimpleListResponseVo {

    @Schema(description = "商品系列ID")
    private String id;

    @Schema(description = "品牌ID")
    private String brandId;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态（StatusEnum）")
    private StatusEnum status;

    @Schema(description = "排序")
    private Long sort;
}
