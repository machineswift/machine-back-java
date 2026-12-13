package com.machine.app.admin.scm.attribute.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.scm.category.ScmAttributeGroupTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 属性分组基础信息（应用于 page_simple 组件弹窗分页）
 */
@Data
@Schema
@NoArgsConstructor
public class ScmAttributeGroupSimpleListResponseVo {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "组类型（ScmAttributeGroupTypeEnum）")
    private ScmAttributeGroupTypeEnum groupType;

    @Schema(description = "状态（StatusEnum）")
    private StatusEnum status;
}
