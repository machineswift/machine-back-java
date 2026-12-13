package com.machine.app.admin.scm.product.controller.vo.request;

import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * SPU 身份信息变更（类目/品牌/系列/编码/关键属性）。
 *
 * <p>仅在未提交审核、已拒绝、已取消状态下允许。
 */
@Data
@Schema
@NoArgsConstructor
public class ScmSpuChangeIdentityRequestVo {

    @NotBlank(message = "SPU ID不能为空")
    @Schema(description = "SPU ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @NotBlank(message = "类目ID不能为空")
    @Schema(description = "类目ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryId;

    @NotBlank(message = "品牌ID不能为空")
    @Schema(description = "品牌ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String brandId;

    @Schema(description = "商品系列ID，需属于所选品牌且为启用状态；传空表示不关联系列")
    private String seriesId;

    @NotBlank(message = "SPU编码不能为空")
    @Schema(description = "SPU编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Valid
    @NotEmpty(message = "关键属性值不能为空")
    @Schema(description = "关键属性值", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ScmAttributeValueItemDto> attributeValueList;
}
