package com.machine.client.data.merchant.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantAccountTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class DataMerchantSettlementDetailOutputDto {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "商家ID")
    private String merchantId;

    @Schema(description = "账户类型")
    private DataMerchantAccountTypeEnum accountType;

    @Schema(description = "开户银行")
    private String bankName;

    @Schema(description = "开户支行")
    private String bankBranchName;

    @Schema(description = "账户名称")
    private String accountName;

    @Schema(description = "银行账号")
    private String accountNo;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "是否默认账户")
    private Boolean defaultFlag;

    @Schema(description = "状态")
    private StatusEnum status;

    @Schema(description = "排序，sort值大的排序靠前")
    private Long sort;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建时间")
    private Long createTime;

    @Schema(description = "修改人")
    private String updateBy;

    @Schema(description = "更新时间")
    private Long updateTime;
}
