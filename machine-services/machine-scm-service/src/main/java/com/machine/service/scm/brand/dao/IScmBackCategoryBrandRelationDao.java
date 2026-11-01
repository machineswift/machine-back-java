package com.machine.service.scm.brand.dao;

import com.machine.service.scm.brand.dao.entity.ScmBackCategoryBrandRelationEntity;

import java.util.Collection;
import java.util.List;

public interface IScmBackCategoryBrandRelationDao {

    void insertBatch(List<ScmBackCategoryBrandRelationEntity> entityList);

    List<ScmBackCategoryBrandRelationEntity> listByBrandId(String brandId);

    List<ScmBackCategoryBrandRelationEntity> listByBrandIdSet(Collection<String> brandIdSet);

    List<ScmBackCategoryBrandRelationEntity> listByBackCategoryId(String backCategoryId);

    List<ScmBackCategoryBrandRelationEntity> listByBackCategoryIdSet(Collection<String> backCategoryIdSet);

    long countByBrandId(String brandId);

    void deleteByBrandId(String brandId);
}
