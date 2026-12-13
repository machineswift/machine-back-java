package com.machine.app.admin.scm.product.controller.vo.request;

import com.machine.client.scm.product.dto.ScmSkuItemDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmSkuBatchUpdateRequestVo {

    @NotBlank(message = "商品ID不能为空")
    @Size(max = 32, message = "商品ID长度不能超过32")
    @Schema(description = "商品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String productId;

    @Valid
    @NotNull(message = "SKU列表不能为空")
    @Size(min = 1, max = 200, message = "SKU数量必须在1~200之间")
    @Schema(description = "待修改的SKU集合，元素id必填；只更新传入的SKU，不传的保持原样；"
            + "附件不在此提交，由「修改单个SKU附件」接口维护", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ScmSkuItemDto> skuList;
}
