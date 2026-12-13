package com.machine.client.scm.product.dto.input;

import com.machine.sdk.base.envm.scm.product.ScmProductSaleStatusEnum;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScmProductUpdateSaleStatusInputDto {

    @NotBlank
    private String id;

    @NotNull
    private ScmProductSaleStatusEnum saleStatus;

    private String reason;
}
