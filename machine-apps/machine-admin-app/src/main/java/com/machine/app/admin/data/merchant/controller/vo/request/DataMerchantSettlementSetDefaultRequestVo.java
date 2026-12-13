package com.machine.app.admin.data.merchant.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class DataMerchantSettlementSetDefaultRequestVo {

    @NotBlank(message = "ID不能为空")
    @Schema(description = "ID")
    private String id;
}
