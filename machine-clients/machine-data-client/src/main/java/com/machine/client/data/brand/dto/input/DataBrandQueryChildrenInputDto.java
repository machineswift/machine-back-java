package com.machine.client.data.brand.dto.input;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 子品牌分页查询条件：通用品牌查询条件 + 父品牌ID
 */
@Data
@Schema
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DataBrandQueryChildrenInputDto extends DataBrandQueryPageInputDto {

    @NotBlank(message = "父品牌ID不能为空")
    @Schema(description = "父品牌ID（根节点为 root）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String parentId;
}
