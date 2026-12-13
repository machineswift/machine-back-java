package com.machine.service.scm.freight.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@TableName("t_scm_freight_template_rule")
@EqualsAndHashCode(callSuper = true)
public class ScmFreightTemplateRuleEntity extends BaseEntity {

    @TableField("template_id")
    private String templateId;

    @TableField("name")
    private String name;

    @TableField("first_unit")
    private BigDecimal firstUnit;

    @TableField("first_fee")
    private BigDecimal firstFee;

    @TableField("additional_unit")
    private BigDecimal additionalUnit;

    @TableField("additional_fee")
    private BigDecimal additionalFee;

    @TableField("sort")
    private Long sort;

    @TableField("features")
    private String features;
}
