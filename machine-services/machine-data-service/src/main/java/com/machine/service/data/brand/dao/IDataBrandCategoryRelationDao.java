package com.machine.service.data.brand.dao;

import com.machine.service.data.brand.dao.mapper.entity.DataBrandCategoryRelationEntity;

import java.util.List;
import java.util.Set;

public interface IDataBrandCategoryRelationDao {

    void insertBatch(List<DataBrandCategoryRelationEntity> entityList);

    void deleteByBrandId(String brandId);

    Long selectCountByCategoryId(String categoryId);

    List<DataBrandCategoryRelationEntity> listByBrandId(String brandId);

    List<DataBrandCategoryRelationEntity> listByBrandIdSet(Set<String> brandIdSet);

    Set<String> selectBrandIdSetByCategoryIdSet(Set<String> categoryIdSet);
}
