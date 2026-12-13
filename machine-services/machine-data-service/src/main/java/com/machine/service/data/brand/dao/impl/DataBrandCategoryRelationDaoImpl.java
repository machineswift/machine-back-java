package com.machine.service.data.brand.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.service.data.brand.dao.IDataBrandCategoryRelationDao;
import com.machine.service.data.brand.dao.mapper.DataBrandCategoryRelationMapper;
import com.machine.service.data.brand.dao.mapper.entity.DataBrandCategoryRelationEntity;
import com.machine.starter.mq.producer.DataBrandIndexEventPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public class DataBrandCategoryRelationDaoImpl implements IDataBrandCategoryRelationDao {

    @Autowired
    private DataBrandCategoryRelationMapper relationMapper;

    @Autowired
    private DataBrandIndexEventPublisher indexPublisher;

    @Override
    public void insertBatch(List<DataBrandCategoryRelationEntity> entityList) {
        if (CollectionUtil.isEmpty(entityList)) {
            return;
        }
        relationMapper.insert(entityList);
        entityList.stream()
                .map(DataBrandCategoryRelationEntity::getBrandId)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .forEach(indexPublisher::publish);
    }

    @Override
    public void deleteByBrandId(String brandId) {
        if (StrUtil.isBlank(brandId)) {
            return;
        }
        Wrapper<DataBrandCategoryRelationEntity> wrapper = new LambdaQueryWrapper<DataBrandCategoryRelationEntity>()
                .eq(DataBrandCategoryRelationEntity::getBrandId, brandId);
        int rows = relationMapper.delete(wrapper);
        if (rows > 0) {
            indexPublisher.publish(brandId);
        }
    }

    @Override
    public Long selectCountByCategoryId(String categoryId) {
        if (StrUtil.isBlank(categoryId)) {
            return 0L;
        }
        Wrapper<DataBrandCategoryRelationEntity> wrapper = new LambdaQueryWrapper<DataBrandCategoryRelationEntity>()
                .eq(DataBrandCategoryRelationEntity::getCategoryId, categoryId);
        return relationMapper.selectCount(wrapper);
    }

    @Override
    public List<DataBrandCategoryRelationEntity> listByBrandId(String brandId) {
        if (StrUtil.isBlank(brandId)) {
            return List.of();
        }
        Wrapper<DataBrandCategoryRelationEntity> wrapper = new LambdaQueryWrapper<DataBrandCategoryRelationEntity>()
                .eq(DataBrandCategoryRelationEntity::getBrandId, brandId);
        return relationMapper.selectList(wrapper);
    }

    @Override
    public List<DataBrandCategoryRelationEntity> listByBrandIdSet(Set<String> brandIdSet) {
        if (CollectionUtil.isEmpty(brandIdSet)) {
            return List.of();
        }
        Wrapper<DataBrandCategoryRelationEntity> wrapper = new LambdaQueryWrapper<DataBrandCategoryRelationEntity>()
                .in(DataBrandCategoryRelationEntity::getBrandId, brandIdSet);
        return relationMapper.selectList(wrapper);
    }

    @Override
    public Set<String> selectBrandIdSetByCategoryIdSet(Set<String> categoryIdSet) {
        if (CollectionUtil.isEmpty(categoryIdSet)) {
            return Set.of();
        }
        return relationMapper.selectBrandIdSetByCategoryIdSet(categoryIdSet);
    }
}
