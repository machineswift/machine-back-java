package com.machine.service.scm.brand.dao;

import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.brand.dao.entity.ScmBackCategoryBrandRelationEntity;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface IScmBackCategoryBrandRelationDao {

    void insertBatch(List<ScmBackCategoryBrandRelationEntity> entityList);

    void deleteByBrandId(String brandId);

    List<ScmBackCategoryBrandRelationEntity> listByBrandId(String brandId);

    List<ScmBackCategoryBrandRelationEntity> listByBrandIdSet(Collection<String> brandIdSet);

    List<ScmBackCategoryBrandRelationEntity> listByBackCategoryId(String backCategoryId);

    /**
     * 查询关联了指定后台分类集合的品牌ID集合（去重）
     */
    Set<String> selectBrandIdSetByBackCategoryIdSet(Collection<String> backCategoryIdSet);

    long countByBrandId(String brandId);

    /**
     * 按品牌ID集合统计关联的后台分类数量
     */
    List<IdCountDto> countBackCategoryByBrandIdSet(Collection<String> brandIdSet);

    /**
     * 按后台分类ID集合统计关联的品牌数量
     */
    List<IdCountDto> countBrandByBackCategoryIdSet(Collection<String> backCategoryIdSet);

    /**
     * 统计指定后台分类集合关联的品牌关系数量
     */
    long countByBackCategoryIdSet(Collection<String> backCategoryIdSet);

}
