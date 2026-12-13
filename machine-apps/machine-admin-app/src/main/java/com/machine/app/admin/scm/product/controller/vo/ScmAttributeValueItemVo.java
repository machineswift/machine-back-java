package com.machine.app.admin.scm.product.controller.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScmAttributeValueItemVo {

    @Schema(description = "属性ID")
    private String attributeId;

    @Schema(description = "属性名称")
    private String attributeName;

    @Schema(description = "属性值ID")
    private String attributeValueId;

    @Schema(description = "属性值名称")
    private String attributeValueName;

}
