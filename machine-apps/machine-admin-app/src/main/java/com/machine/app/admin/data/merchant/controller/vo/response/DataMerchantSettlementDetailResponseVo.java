package com.machine.app.admin.data.merchant.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantAccountTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class DataMerchantSettlementDetailResponseVo {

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

    @Schema(description = "创建人ID")
    private String createBy;

    @Schema(description = "创建人姓名")
    private String createName;

    @Schema(description = "创建时间（Unix 时间戳）")
    private Long createTime;

    @Schema(description = "操作人ID")
    private String updateBy;

    @Schema(description = "操作人姓名")
    private String updateName;

    @Schema(description = "更新时间（Unix 时间戳）")
    private Long updateTime;
}
