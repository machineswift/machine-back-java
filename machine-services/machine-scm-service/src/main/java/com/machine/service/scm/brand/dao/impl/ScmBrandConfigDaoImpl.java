package com.machine.service.scm.brand.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigQueryPageInputDto;
import com.machine.service.scm.brand.dao.IScmBrandConfigDao;
import com.machine.service.scm.brand.dao.entity.ScmBrandConfigEntity;
import com.machine.service.scm.brand.dao.mapper.ScmBrandConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public class ScmBrandConfigDaoImpl implements IScmBrandConfigDao {

    @Autowired
    private ScmBrandConfigMapper brandConfigMapper;

    @Override
    public String insert(ScmBrandConfigEntity entity) {
        brandConfigMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return brandConfigMapper.deleteById(id);
    }

    @Override
    public int updateById(ScmBrandConfigEntity entity) {
        return brandConfigMapper.updateById(entity);
    }

    @Override
    public ScmBrandConfigEntity getById(String id) {
        return brandConfigMapper.selectById(id);
    }

    @Override
    public ScmBrandConfigEntity getByBrandId(String brandId) {
        return brandConfigMapper.selectOne(new LambdaQueryWrapper<ScmBrandConfigEntity>()
                .eq(ScmBrandConfigEntity::getBrandId, brandId));
    }

    @Override
    public IPage<ScmBrandConfigEntity> selectPage(ScmBrandConfigQueryPageInputDto inputDto,
                                                  Collection<String> backCategoryIdIn) {
        Page<ScmBrandConfigEntity> page = new Page<>(inputDto.getCurrent(), inputDto.getSize());
        return brandConfigMapper.selectPage(inputDto, backCategoryIdIn, page);
    }
}
