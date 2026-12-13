package com.machine.service.scm.product.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.scm.product.dto.input.ScmSpuQueryPageInputDto;
import com.machine.service.scm.product.dao.IScmSpuDao;
import com.machine.service.scm.product.dao.mapper.ScmSpuMapper;
import com.machine.service.scm.product.dao.mapper.entity.ScmSpuEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class ScmSpuDaoImpl implements IScmSpuDao {

    @Autowired
    private ScmSpuMapper spuMapper;

    @Override
    public String insert(ScmSpuEntity entity) {
        spuMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return spuMapper.deleteById(id);
    }

    @Override
    public int update(ScmSpuEntity entity) {
        return spuMapper.updateById(entity);
    }

    @Override
    public ScmSpuEntity getById(String id) {
        return spuMapper.selectById(id);
    }

    @Override
    public List<ScmSpuEntity> listByIdSet(Collection<String> idSet) {
        if (CollectionUtil.isEmpty(idSet)) {
            return List.of();
        }
        return spuMapper.selectList(new LambdaQueryWrapper<ScmSpuEntity>()
                .in(ScmSpuEntity::getId, idSet));
    }

    @Override
    public ScmSpuEntity getByCode(String code) {
        if (StrUtil.isBlank(code)) {
            return null;
        }
        return spuMapper.selectOne(new LambdaQueryWrapper<ScmSpuEntity>()
                .eq(ScmSpuEntity::getCode, code)
        );
    }

    @Override
    public long countByBrandIdAndName(String brandId, String name) {
        if (StrUtil.isBlank(brandId) || StrUtil.isBlank(name)) {
            return 0L;
        }
        return spuMapper.selectCount(new LambdaQueryWrapper<ScmSpuEntity>()
                .eq(ScmSpuEntity::getBrandId, brandId)
                .eq(ScmSpuEntity::getName, name)
        );
    }

    @Override
    public ScmSpuEntity getByBrandIdAndName(String brandId, String name) {
        if (StrUtil.isBlank(brandId) || StrUtil.isBlank(name)) {
            return null;
        }
        return spuMapper.selectOne(new LambdaQueryWrapper<ScmSpuEntity>()
                .eq(ScmSpuEntity::getBrandId, brandId)
                .eq(ScmSpuEntity::getName, name)
        );
    }

    @Override
    public List<ScmSpuEntity> listByCategoryId(String categoryId) {
        if (StrUtil.isBlank(categoryId)) {
            return List.of();
        }
        return spuMapper.selectList(new LambdaQueryWrapper<ScmSpuEntity>()
                .eq(ScmSpuEntity::getCategoryId, categoryId)
                .orderByDesc(ScmSpuEntity::getSort)
        );
    }

    @Override
    public long countByCategoryIdIn(Collection<String> categoryIdSet) {
        if (CollectionUtil.isEmpty(categoryIdSet)) {
            return 0L;
        }
        return spuMapper.selectCount(new LambdaQueryWrapper<ScmSpuEntity>()
                .in(ScmSpuEntity::getCategoryId, categoryIdSet));
    }

    @Override
    public long countByBrandId(String brandId) {
        if (StrUtil.isBlank(brandId)) {
            return 0L;
        }
        return spuMapper.selectCount(new LambdaQueryWrapper<ScmSpuEntity>()
                .eq(ScmSpuEntity::getBrandId, brandId));
    }

    @Override
    public long countBySeriesId(String seriesId) {
        if (StrUtil.isBlank(seriesId)) {
            return 0L;
        }
        return spuMapper.selectCount(new LambdaQueryWrapper<ScmSpuEntity>()
                .eq(ScmSpuEntity::getSeriesId, seriesId));
    }

    @Override
    public List<String> listIdByCategoryIdIn(Set<String> categoryIdSet) {
        if (CollectionUtil.isEmpty(categoryIdSet)) {
            return List.of();
        }
        return listId(new LambdaQueryWrapper<ScmSpuEntity>()
                .in(ScmSpuEntity::getCategoryId, categoryIdSet));
    }

    private List<String> listId(LambdaQueryWrapper<ScmSpuEntity> wrapper) {
        return spuMapper.selectList(wrapper.select(ScmSpuEntity::getId)).stream()
                .map(ScmSpuEntity::getId)
                .collect(Collectors.toList());
    }

    @Override
    public IPage<ScmSpuEntity> selectPage(ScmSpuQueryPageInputDto inputDto, Set<String> categoryIdIn) {
        Page<ScmSpuEntity> page = new Page<>(inputDto.getCurrent(), inputDto.getSize());
        return spuMapper.selectPage(inputDto, categoryIdIn, page);
    }
}
