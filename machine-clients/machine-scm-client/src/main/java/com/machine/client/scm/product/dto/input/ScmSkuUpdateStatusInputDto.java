package com.machine.client.scm.product.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScmSkuUpdateStatusInputDto {

    @NotBlank
    @Size(max = 32)
    private String skuId;

    @NotNull
    private StatusEnum status;
}
