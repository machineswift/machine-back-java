package com.machine.service.scm.product.dao;

import com.machine.service.scm.product.dao.mapper.entity.ScmSpuAttributeValueEntity;

import java.util.List;

public interface IScmSpuAttributeValueDao {

    String insert(ScmSpuAttributeValueEntity entity);

    int deleteById(String id);

    int update(ScmSpuAttributeValueEntity entity);

    ScmSpuAttributeValueEntity getById(String id);

    List<ScmSpuAttributeValueEntity> listBySpuId(String spuId);

    /**
     * 按属性值ID统计引用数量
     */
    long countByAttributeValueId(String attributeValueId);

    /**
     * 按属性ID统计引用数量
     */
    long countByAttributeId(String attributeId);

    int deleteBySpuId(String spuId);
}
