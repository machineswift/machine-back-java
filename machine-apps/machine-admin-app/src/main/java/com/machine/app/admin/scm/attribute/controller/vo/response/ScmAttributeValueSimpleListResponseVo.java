package com.machine.app.admin.scm.attribute.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class ScmAttributeValueSimpleListResponseVo {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "属性ID")
    private String attributeId;

    @Schema(description = "属性值编码")
    private String code;

    @Schema(description = "属性值名称")
    private String name;

    @Schema(description = "属性值实际值")
    private String value;

    @Schema(description = "排序，sort值大的排序靠前")
    private Long sort;

    @Schema(description = "状态（StatusEnum）")
    private StatusEnum status;
}
