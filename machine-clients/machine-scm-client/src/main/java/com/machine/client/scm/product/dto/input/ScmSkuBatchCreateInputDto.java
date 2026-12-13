package com.machine.client.scm.product.dto.input;

import com.machine.client.scm.product.dto.ScmSkuItemDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ScmSkuBatchCreateInputDto {

    @NotBlank
    @Size(max = 32)
    private String productId;

    /**
     * 新增的 SKU 集合，元素不带 id；附件不在此提交，由 update_media 按单个 SKU 维护。
     */
    @Valid
    @NotNull
    @Size(min = 1, max = 200)
    private List<ScmSkuItemDto> skuList;
}
