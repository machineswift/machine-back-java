package com.machine.client.scm.product.dto.input;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScmProductUpdateFreightTemplateInputDto {

    @NotBlank
    private String id;

    /**
     * 运费模板ID；传 null 表示取消关联，回落到商家默认模板。
     */
    @Size(max = 32)
    private String freightTemplateId;
}
