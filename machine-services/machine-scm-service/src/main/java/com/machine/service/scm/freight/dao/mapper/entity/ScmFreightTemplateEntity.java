package com.machine.service.scm.freight.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@TableName("t_scm_freight_template")
@EqualsAndHashCode(callSuper = true)
public class ScmFreightTemplateEntity extends BaseEntity {

    @TableField("merchant_id")
    private String merchantId;

    @TableField("name")
    private String name;

    @TableField("charge_type")
    private String chargeType;

    @TableField("fit_type")
    private String fitType;

    @TableField("combine_type")
    private String combineType;

    @TableField("free_over_amount")
    private BigDecimal freeOverAmount;

    @TableField("default_first_unit")
    private BigDecimal defaultFirstUnit;

    @TableField("default_first_fee")
    private BigDecimal defaultFirstFee;

    @TableField("default_additional_unit")
    private BigDecimal defaultAdditionalUnit;

    @TableField("default_additional_fee")
    private BigDecimal defaultAdditionalFee;

    @TableField("status")
    private StatusEnum status;

    @TableField("default_flag")
    private Boolean defaultFlag;

    @TableField("sort")
    private Long sort;

    @TableField("features")
    private String features;
}
