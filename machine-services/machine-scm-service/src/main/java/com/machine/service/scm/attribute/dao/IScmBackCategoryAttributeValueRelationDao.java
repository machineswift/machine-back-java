package com.machine.service.scm.attribute.dao;

import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmBackCategoryAttributeValueRelationEntity;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface IScmBackCategoryAttributeValueRelationDao {

    /**
     * 批量新增关联关系
     */
    void batchInsert(List<ScmBackCategoryAttributeValueRelationEntity> entityList);

    /**
     * 按属性值ID删除关联关系
     */
    int deleteByAttributeValueId(String attributeValueId);

    /**
     * 按属性值ID集合和后台分类ID集合删除关联关系
     */
    int deleteByAttributeValueIdSetAndBackCategoryIdSet(Collection<String> attributeValueIdSet,
                                                        Collection<String> backCategoryIdSet);

    /**
     * 按后台分类ID集合查询关联关系
     */
    List<ScmBackCategoryAttributeValueRelationEntity> listByBackCategoryIdSet(Set<String> backCategoryIdSet);

    /**
     * 按属性ID与后台分类ID集合查询关联关系
     */
    List<ScmBackCategoryAttributeValueRelationEntity> listByAttributeIdAndBackCategoryIdSet(
            String attributeId, Set<String> backCategoryIdSet);

    /**
     * 按后台分类ID集合统计关联的属性值数量
     */
    long countByBackCategoryIdSet(Set<String> backCategoryIdSet);

    /**
     * 按属性ID统计关联的后台分类数量
     */
    long countByAttributeId(String attributeId);

    /**
     * 按属性值ID统计关联的后台分类数量
     */
    long countByAttributeValueId(String attributeValueId);

    /**
     * 按属性值ID集合查询关联关系
     */
    List<ScmBackCategoryAttributeValueRelationEntity> listByAttributeValueIdSet(Set<String> attributeValueIdSet);

    /**
     * 按属性值ID集合统计关联的后台分类数量
     */
    List<IdCountDto> countBackCategoryByAttributeValueIdSet(Collection<String> attributeValueIdSet);

}
