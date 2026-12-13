package com.machine.service.scm.product.dao;

import com.machine.service.scm.product.dao.mapper.entity.ScmProductAttributeValueEntity;

import java.util.List;

public interface IScmProductAttributeValueDao {

    String insert(ScmProductAttributeValueEntity entity);

    int deleteById(String id);

    int update(ScmProductAttributeValueEntity entity);

    ScmProductAttributeValueEntity getById(String id);

    List<ScmProductAttributeValueEntity> listByProductId(String productId);

    /**
     * 按属性值ID统计引用数量
     */
    long countByAttributeValueId(String attributeValueId);

    /**
     * 按属性ID统计引用数量
     */
    long countByAttributeId(String attributeId);

    int deleteByProductId(String productId);
}
