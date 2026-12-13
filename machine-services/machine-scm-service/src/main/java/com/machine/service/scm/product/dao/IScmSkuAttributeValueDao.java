package com.machine.service.scm.product.dao;

import com.machine.service.scm.product.dao.mapper.entity.ScmSkuAttributeValueEntity;

import java.util.List;

public interface IScmSkuAttributeValueDao {

    String insert(ScmSkuAttributeValueEntity entity);

    int deleteById(String id);

    int update(ScmSkuAttributeValueEntity entity);

    ScmSkuAttributeValueEntity getById(String id);

    List<ScmSkuAttributeValueEntity> listBySkuId(String skuId);

    /**
     * 按属性值ID统计引用数量
     */
    long countByAttributeValueId(String attributeValueId);

    /**
     * 按属性ID统计引用数量
     */
    long countByAttributeId(String attributeId);

    int deleteBySkuId(String skuId);
}
