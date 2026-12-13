package com.machine.service.scm.freight.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@TableName("t_scm_freight_template_rule_area")
@EqualsAndHashCode(callSuper = true)
public class ScmFreightTemplateRuleAreaEntity extends BaseEntity {

    @TableField("rule_id")
    private String ruleId;

    @TableField("area_id")
    private String areaId;
}
