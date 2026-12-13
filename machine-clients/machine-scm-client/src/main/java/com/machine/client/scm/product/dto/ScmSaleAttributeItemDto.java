package com.machine.client.scm.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ScmSaleAttributeItemDto {

    @NotBlank
    private String attributeId;

    @NotEmpty
    private List<String> attributeValueIdList;
}
