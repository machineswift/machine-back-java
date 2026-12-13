package com.machine.service.scm.series.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.client.scm.series.dto.input.ScmSeriesQueryListInputDto;
import com.machine.service.scm.series.dao.IScmSeriesDao;
import com.machine.service.scm.series.dao.entity.ScmSeriesEntity;
import com.machine.service.scm.series.dao.mapper.ScmSeriesMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public class ScmSeriesDaoImpl implements IScmSeriesDao {

    @Autowired
    private ScmSeriesMapper seriesMapper;

    @Override
    public String insert(ScmSeriesEntity entity) {
        seriesMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        if (StrUtil.isBlank(id)) {
            return 0;
        }
        return seriesMapper.deleteById(id);
    }

    @Override
    public int updateById(ScmSeriesEntity entity) {
        return seriesMapper.updateById(entity);
    }

    @Override
    public ScmSeriesEntity getById(String id) {
        if (StrUtil.isBlank(id)) {
            return null;
        }
        return seriesMapper.selectById(id);
    }

    @Override
    public ScmSeriesEntity getByBrandIdAndName(String brandId, String name) {
        if (StrUtil.isBlank(brandId) || StrUtil.isBlank(name)) {
            return null;
        }
        return seriesMapper.selectOne(new LambdaQueryWrapper<ScmSeriesEntity>()
                .eq(ScmSeriesEntity::getBrandId, brandId)
                .eq(ScmSeriesEntity::getName, name));
    }

    @Override
    public List<ScmSeriesEntity> list(ScmSeriesQueryListInputDto inputDto,
                                      Collection<String> backCategoryIdIn) {
        return seriesMapper.selectSeriesList(inputDto, backCategoryIdIn);
    }

    @Override
    public List<ScmSeriesEntity> listByIdSet(Collection<String> idSet) {
        if (CollectionUtil.isEmpty(idSet)) {
            return List.of();
        }
        return seriesMapper.selectList(new LambdaQueryWrapper<ScmSeriesEntity>()
                .in(ScmSeriesEntity::getId, idSet));
    }

    @Override
    public long countByNameExcludeId(String brandId, String name, String excludeId) {
        return seriesMapper.selectCount(new LambdaQueryWrapper<ScmSeriesEntity>()
                .eq(ScmSeriesEntity::getBrandId, brandId)
                .eq(ScmSeriesEntity::getName, name)
                .ne(StrUtil.isNotBlank(excludeId), ScmSeriesEntity::getId, excludeId));
    }

    @Override
    public long countByBrandId(String brandId) {
        if (StrUtil.isBlank(brandId)) {
            return 0L;
        }
        return seriesMapper.selectCount(new LambdaQueryWrapper<ScmSeriesEntity>()
                .eq(ScmSeriesEntity::getBrandId, brandId));
    }
}
