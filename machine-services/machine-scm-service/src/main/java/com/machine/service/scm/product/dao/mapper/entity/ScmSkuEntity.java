package com.machine.service.scm.product.dao.mapper.entity;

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
@TableName("t_scm_sku")
@EqualsAndHashCode(callSuper = true)
public class ScmSkuEntity extends BaseEntity {

    @TableField("product_id")
    private String productId;

    @TableField("code")
    private String code;

    @TableField("name")
    private String name;

    @TableField("barcode")
    private String barcode;

    @TableField("spec_sign")
    private String specSign;

    @TableField("sale_price")
    private BigDecimal salePrice;

    @TableField("market_price")
    private BigDecimal marketPrice;

    @TableField("cost_price")
    private BigDecimal costPrice;

    @TableField("weight")
    private BigDecimal weight;

    @TableField("volume")
    private BigDecimal volume;

    @TableField("status")
    private StatusEnum status;

    @TableField("sort")
    private Long sort;

    @TableField("features")
    private String features;
}
