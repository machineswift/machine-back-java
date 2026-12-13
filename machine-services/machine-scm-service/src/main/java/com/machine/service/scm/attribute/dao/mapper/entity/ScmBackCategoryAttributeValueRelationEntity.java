package com.machine.service.scm.attribute.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@TableName("t_scm_back_category_attribute_value_relation")
@EqualsAndHashCode(callSuper = true)
public class ScmBackCategoryAttributeValueRelationEntity extends BaseEntity {

    @TableField("back_category_id")
    private String backCategoryId;

    @TableField("attribute_id")
    private String attributeId;

    @TableField("attribute_value_id")
    private String attributeValueId;

    @TableField("sort")
    private Long sort;

    @TableField("features")
    private String features;
}
