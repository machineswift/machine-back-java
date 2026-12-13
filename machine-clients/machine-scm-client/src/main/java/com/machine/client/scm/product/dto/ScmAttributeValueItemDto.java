package com.machine.client.scm.product.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScmAttributeValueItemDto {

    @NotBlank
    private String attributeId;

    @NotBlank
    private String attributeValueId;
}
