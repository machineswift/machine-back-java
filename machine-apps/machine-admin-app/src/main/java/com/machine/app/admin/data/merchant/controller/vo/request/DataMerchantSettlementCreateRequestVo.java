package com.machine.app.admin.data.merchant.controller.vo.request;

import com.machine.sdk.base.envm.data.merchant.DataMerchantAccountTypeEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class DataMerchantSettlementCreateRequestVo {

    @NotBlank(message = "商家ID不能为空")
    @Schema(description = "商家ID")
    private String merchantId;

    @NotNull(message = "账户类型不能为空")
    @Schema(description = "账户类型")
    private DataMerchantAccountTypeEnum accountType;

    @NotBlank(message = "开户银行不能为空")
    @Schema(description = "开户银行")
    private String bankName;

    @Schema(description = "开户支行")
    private String bankBranchName;

    @NotBlank(message = "账户名称不能为空")
    @Schema(description = "账户名称")
    private String accountName;

    @NotBlank(message = "银行账号不能为空")
    @Schema(description = "银行账号")
    private String accountNo;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "是否默认账户")
    private Boolean defaultFlag;

    @Schema(description = "排序，sort值大的排序靠前")
    private Long sort;

    @Schema(description = "描述")
    private String description;
}
