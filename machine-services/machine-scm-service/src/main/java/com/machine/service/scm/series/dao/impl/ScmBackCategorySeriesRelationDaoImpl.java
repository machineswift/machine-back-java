package com.machine.service.scm.series.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.series.dao.IScmBackCategorySeriesRelationDao;
import com.machine.service.scm.series.dao.entity.ScmBackCategorySeriesRelationEntity;
import com.machine.service.scm.series.dao.mapper.ScmBackCategorySeriesRelationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public class ScmBackCategorySeriesRelationDaoImpl implements IScmBackCategorySeriesRelationDao {

    @Autowired
    private ScmBackCategorySeriesRelationMapper relationMapper;

    @Override
    public void insertBatch(List<ScmBackCategorySeriesRelationEntity> entityList) {
        if (CollectionUtil.isEmpty(entityList)) {
            return;
        }
        relationMapper.insert(entityList);
    }

    @Override
    public int deleteBySeriesId(String seriesId) {
        if (StrUtil.isBlank(seriesId)) {
            return 0;
        }
        return relationMapper.delete(new LambdaQueryWrapper<ScmBackCategorySeriesRelationEntity>()
                .eq(ScmBackCategorySeriesRelationEntity::getSeriesId, seriesId));
    }

    @Override
    public List<ScmBackCategorySeriesRelationEntity> listBySeriesId(String seriesId) {
        if (StrUtil.isBlank(seriesId)) {
            return List.of();
        }
        return relationMapper.selectList(new LambdaQueryWrapper<ScmBackCategorySeriesRelationEntity>()
                .eq(ScmBackCategorySeriesRelationEntity::getSeriesId, seriesId)
                .orderByDesc(ScmBackCategorySeriesRelationEntity::getSort)
                .orderByAsc(ScmBackCategorySeriesRelationEntity::getBackCategoryId));
    }

    @Override
    public long countBySeriesId(String seriesId) {
        if (StrUtil.isBlank(seriesId)) {
            return 0;
        }
        return relationMapper.selectCount(new LambdaQueryWrapper<ScmBackCategorySeriesRelationEntity>()
                .eq(ScmBackCategorySeriesRelationEntity::getSeriesId, seriesId));
    }

    @Override
    public List<IdCountDto> countBySeriesIdSet(Collection<String> seriesIdSet) {
        if (CollectionUtil.isEmpty(seriesIdSet)) {
            return List.of();
        }
        return relationMapper.countBySeriesIdSet(seriesIdSet);
    }

    @Override
    public long countByBackCategoryIdSet(Collection<String> backCategoryIdSet) {
        if (CollectionUtil.isEmpty(backCategoryIdSet)) {
            return 0L;
        }
        return relationMapper.selectCount(new LambdaQueryWrapper<ScmBackCategorySeriesRelationEntity>()
                .in(ScmBackCategorySeriesRelationEntity::getBackCategoryId, backCategoryIdSet));
    }
}
