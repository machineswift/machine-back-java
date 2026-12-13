package com.machine.client.scm.product.dto.input;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ScmSkuBatchDeleteInputDto {

    @NotBlank
    @Size(max = 32)
    private String productId;

    @NotEmpty
    @Size(max = 200)
    private List<String> skuIdList;
}
