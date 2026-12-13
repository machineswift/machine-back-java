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
public class ScmSkuBatchUpdateInputDto {

    @NotBlank
    @Size(max = 32)
    private String productId;

    /**
     * 待修改的 SKU 集合，元素 id 必填；只更新传入的 SKU，不传的保持原样，
     * 附件不在此提交，由 update_media 按单个 SKU 维护。
     */
    @Valid
    @NotNull
    @Size(min = 1, max = 200)
    private List<ScmSkuItemDto> skuList;
}
