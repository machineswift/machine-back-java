package com.machine.client.scm.product.dto.input;

import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * SPU 身份信息变更（类目/品牌/系列/编码/关键属性）。
 *
 * <p>仅在未提交审核、已拒绝、已取消状态下允许；待审核与已通过状态禁止变更。
 */
@Data
@NoArgsConstructor
public class ScmSpuChangeIdentityInputDto {

    @NotBlank
    private String id;

    @NotBlank
    private String categoryId;

    @NotBlank
    private String brandId;

    private String seriesId;

    @NotBlank
    private String code;

    @Valid
    @NotEmpty
    private List<ScmAttributeValueItemDto> attributeValueList;
}
