package com.machine.service.scm.product.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@TableName("t_scm_product_attribute_value")
@EqualsAndHashCode(callSuper = true)
public class ScmProductAttributeValueEntity extends BaseEntity {

    @TableField("product_id")
    private String productId;

    @TableField("attribute_id")
    private String attributeId;

    @TableField("attribute_value_id")
    private String attributeValueId;

    @TableField("sort")
    private Long sort;
}
