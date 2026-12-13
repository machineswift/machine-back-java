package com.machine.service.scm.attribute.dao;

import com.machine.client.scm.attribute.dto.input.ScmAttributeValueQueryInputDto;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmAttributeValueEntity;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface IScmAttributeValueDao {

    String insert(ScmAttributeValueEntity entity);

    int deleteById(String id);

    int update(ScmAttributeValueEntity entity);

    int countByAttributeIdAndCode(String attributeId, String code);

    int countByAttributeId(String attributeId);

    int countByAttributeIdAndName(String attributeId, String name);

    ScmAttributeValueEntity getByAttributeIdAndCode(String attributeId, String code);

    ScmAttributeValueEntity getByAttributeIdAndName(String attributeId, String name);

    ScmAttributeValueEntity getById(String id);

    List<ScmAttributeValueEntity> listByIdSet(Collection<String> idSet);

    List<ScmAttributeValueEntity> listByAttributeId(String attributeId);

    /**
     * 按属性ID + 编码/名称/实际值 + 后台分类子树条件查询
     */
    List<ScmAttributeValueEntity> listByCondition(ScmAttributeValueQueryInputDto inputDto,
                                                  Set<String> backCategoryIdIn);

}