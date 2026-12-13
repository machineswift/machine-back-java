package com.machine.service.scm.attribute.dao;

import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmBackCategoryAttributeRelationEntity;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface IScmBackCategoryAttributeRelationDao {

    String insert(ScmBackCategoryAttributeRelationEntity entity);

    void batchInsert(List<ScmBackCategoryAttributeRelationEntity> entityList);

    int deleteById(String id);

    int deleteByBackCategoryId(String backCategoryId);

    int deleteByAttributeId(String attributeId);

    int update(ScmBackCategoryAttributeRelationEntity entity);

    long countByAttributeId(String attributeId);

    long countByBackCategoryIdSet(Set<String> backCategoryIdSet);

    /**
     * 按后台分类ID集合统计关联的属性数量
     */
    List<IdCountDto> countAttributeByBackCategoryIdSet(Collection<String> backCategoryIdSet);

    /**
     * 按属性ID集合统计关联的后台分类数量
     */
    List<IdCountDto> countAttributeByAttributeIdSet(Collection<String> attributeIdSet);

    ScmBackCategoryAttributeRelationEntity getById(String id);

    List<ScmBackCategoryAttributeRelationEntity> listByAttributeIdSet(Set<String> attributeIdSet);

    List<ScmBackCategoryAttributeRelationEntity> listByBackCategoryIdSet(Set<String> backCategoryIdSet);

}