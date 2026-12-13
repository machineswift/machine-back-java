package com.machine.client.data.merchant.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantAccountTypeEnum;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DataMerchantSettlementListOutputDto {

    /**
     * ID
     */
    private String id;

    /**
     * 商家ID
     */
    private String merchantId;

    /**
     * 账户类型
     */
    private DataMerchantAccountTypeEnum accountType;

    /**
     * 开户银行
     */
    private String bankName;

    /**
     * 开户支行
     */
    private String bankBranchName;

    /**
     * 账户名称
     */
    private String accountName;

    /**
     * 银行账号
     */
    private String accountNo;

    /**
     * 币种
     */
    private String currency;

    /**
     * 是否默认账户
     */
    private Boolean defaultFlag;

    /**
     * 状态
     */
    private StatusEnum status;

    /**
     * 排序，sort值大的排序靠前
     */
    private Long sort;

    /**
     * 描述
     */
    private String description;

    /**
     * 创建时间
     */
    private Long createTime;
}
