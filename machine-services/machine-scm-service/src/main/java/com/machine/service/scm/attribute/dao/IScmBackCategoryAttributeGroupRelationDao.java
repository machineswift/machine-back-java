package com.machine.service.scm.attribute.dao;

import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmBackCategoryAttributeGroupRelationEntity;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface IScmBackCategoryAttributeGroupRelationDao {

    void batchInsert(List<ScmBackCategoryAttributeGroupRelationEntity> entityList);

    int deleteByGroupId(String groupId);

    int deleteByBackCategoryId(String backCategoryId);

    long countByGroupId(String groupId);

    long countByBackCategoryIdSet(Set<String> backCategoryIdSet);

    /**
     * 按属性组ID集合统计关联的后台分类数量
     */
    List<IdCountDto> countGroupByGroupIdSet(Collection<String> groupIdSet);

    /**
     * 按后台分类ID集合统计关联的属性组数量
     */
    List<IdCountDto> countGroupByBackCategoryIdSet(Collection<String> backCategoryIdSet);

    List<ScmBackCategoryAttributeGroupRelationEntity> listByGroupId(String groupId);

    List<ScmBackCategoryAttributeGroupRelationEntity> listByGroupIdSet(Set<String> groupIdSet);

    List<ScmBackCategoryAttributeGroupRelationEntity> listByBackCategoryId(String backCategoryId);

    List<ScmBackCategoryAttributeGroupRelationEntity> listByBackCategoryIdSet(Set<String> backCategoryIdSet);

    List<String> listBackCategoryIdByGroupId(String groupId);

    List<String> listGroupIdByBackCategoryIdSet(Set<String> backCategoryIdSet);
}
