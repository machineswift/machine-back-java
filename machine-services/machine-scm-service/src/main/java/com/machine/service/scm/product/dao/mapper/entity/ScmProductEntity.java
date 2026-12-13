package com.machine.service.scm.product.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductBusinessStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductRiskStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductSaleStatusEnum;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@TableName("t_scm_product")
@EqualsAndHashCode(callSuper = true)
public class ScmProductEntity extends BaseEntity {

    @TableField("spu_id")
    private String spuId;

    @TableField("merchant_id")
    private String merchantId;

    @TableField("freight_template_id")
    private String freightTemplateId;

    @TableField("code")
    private String code;

    @TableField("name")
    private String name;

    @TableField("slogan")
    private String slogan;

    @TableField("audit_status")
    private PceAuditStatusEnum auditStatus;

    @TableField("business_status")
    private ScmProductBusinessStatusEnum businessStatus;

    @TableField("sale_status")
    private ScmProductSaleStatusEnum saleStatus;

    @TableField("risk_status")
    private ScmProductRiskStatusEnum riskStatus;

    @TableField("on_sale_time")
    private Long onSaleTime;

    @TableField("off_sale_time")
    private Long offSaleTime;

    @TableField("off_sale_reason")
    private String offSaleReason;

    @TableField("sort")
    private Long sort;

    @TableField("features")
    private String features;
}
