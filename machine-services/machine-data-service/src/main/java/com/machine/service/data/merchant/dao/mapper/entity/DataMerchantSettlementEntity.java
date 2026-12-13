package com.machine.service.data.merchant.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.data.merchant.DataMerchantAccountTypeEnum;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 商家结算账户
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("t_data_merchant_settlement")
public class DataMerchantSettlementEntity extends BaseEntity {

    /**
     * 商家ID
     */
    @TableField("merchant_id")
    private String merchantId;

    /**
     * 账户类型
     */
    @TableField("account_type")
    private DataMerchantAccountTypeEnum accountType;

    /**
     * 开户银行
     */
    @TableField("bank_name")
    private String bankName;

    /**
     * 开户支行
     */
    @TableField("bank_branch_name")
    private String bankBranchName;

    /**
     * 账户名称
     */
    @TableField("account_name")
    private String accountName;

    /**
     * 银行账号
     */
    @TableField("account_no")
    private String accountNo;

    /**
     * 币种
     */
    @TableField("currency")
    private String currency;

    /**
     * 是否默认账户
     */
    @TableField("default_flag")
    private Boolean defaultFlag;

    /**
     * 状态
     */
    @TableField("status")
    private StatusEnum status;

    /**
     * 排序
     */
    @TableField("sort")
    private Long sort;

    /**
     * 描述
     */
    @TableField("description")
    private String description;

}
