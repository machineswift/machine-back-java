package com.machine.service.scm.brand.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.service.scm.brand.dao.IScmBackCategoryBrandRelationDao;
import com.machine.service.scm.brand.dao.entity.ScmBackCategoryBrandRelationEntity;
import com.machine.service.scm.brand.dao.mapper.ScmBackCategoryBrandRelationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public class ScmBackCategoryBrandRelationDaoImpl implements IScmBackCategoryBrandRelationDao {

    @Autowired
    private ScmBackCategoryBrandRelationMapper relationMapper;

    @Override
    public void insertBatch(List<ScmBackCategoryBrandRelationEntity> entityList) {
        if (CollectionUtil.isNotEmpty(entityList)) {
            relationMapper.insert(entityList);
        }
    }

    @Override
    public List<ScmBackCategoryBrandRelationEntity> listByBrandId(String brandId) {
        if (StrUtil.isBlank(brandId)) {
            return List.of();
        }
        return relationMapper.selectList(new LambdaQueryWrapper<ScmBackCategoryBrandRelationEntity>()
                .eq(ScmBackCategoryBrandRelationEntity::getBrandId, brandId)
                .orderByDesc(ScmBackCategoryBrandRelationEntity::getSort)
                .orderByAsc(ScmBackCategoryBrandRelationEntity::getBackCategoryId));
    }

    @Override
    public List<ScmBackCategoryBrandRelationEntity> listByBrandIdSet(Collection<String> brandIdSet) {
        if (CollectionUtil.isEmpty(brandIdSet)) {
            return List.of();
        }
        return relationMapper.selectList(new LambdaQueryWrapper<ScmBackCategoryBrandRelationEntity>()
                .in(ScmBackCategoryBrandRelationEntity::getBrandId, brandIdSet));
    }

    @Override
    public List<ScmBackCategoryBrandRelationEntity> listByBackCategoryId(String backCategoryId) {
        if (StrUtil.isBlank(backCategoryId)) {
            return List.of();
        }
        return relationMapper.selectList(new LambdaQueryWrapper<ScmBackCategoryBrandRelationEntity>()
                .eq(ScmBackCategoryBrandRelationEntity::getBackCategoryId, backCategoryId)
                .orderByDesc(ScmBackCategoryBrandRelationEntity::getSort)
                .orderByAsc(ScmBackCategoryBrandRelationEntity::getBrandId));
    }

    @Override
    public List<ScmBackCategoryBrandRelationEntity> listByBackCategoryIdSet(Collection<String> backCategoryIdSet) {
        if (CollectionUtil.isEmpty(backCategoryIdSet)) {
            return List.of();
        }
        return relationMapper.selectList(new LambdaQueryWrapper<ScmBackCategoryBrandRelationEntity>()
                .in(ScmBackCategoryBrandRelationEntity::getBackCategoryId, backCategoryIdSet));
    }

    @Override
    public long countByBrandId(String brandId) {
        if (StrUtil.isBlank(brandId)) {
            return 0;
        }
        return relationMapper.selectCount(new LambdaQueryWrapper<ScmBackCategoryBrandRelationEntity>()
                .eq(ScmBackCategoryBrandRelationEntity::getBrandId, brandId));
    }

    @Override
    public void deleteByBrandId(String brandId) {
        relationMapper.delete(new LambdaQueryWrapper<ScmBackCategoryBrandRelationEntity>()
                .eq(ScmBackCategoryBrandRelationEntity::getBrandId, brandId));
    }
}
