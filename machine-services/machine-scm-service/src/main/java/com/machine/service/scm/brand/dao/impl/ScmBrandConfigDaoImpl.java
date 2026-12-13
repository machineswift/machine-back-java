package com.machine.service.scm.brand.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigQueryPageInputDto;
import com.machine.service.scm.brand.dao.IScmBrandConfigDao;
import com.machine.service.scm.brand.dao.entity.ScmBrandConfigEntity;
import com.machine.service.scm.brand.dao.mapper.ScmBrandConfigMapper;
import com.machine.starter.mq.producer.DataBrandIndexEventPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public class ScmBrandConfigDaoImpl implements IScmBrandConfigDao {

    @Autowired
    private ScmBrandConfigMapper brandConfigMapper;

    @Autowired
    private DataBrandIndexEventPublisher indexPublisher;

    @Override
    public String insert(ScmBrandConfigEntity entity) {
        brandConfigMapper.insert(entity);
        indexPublisher.publish(entity.getBrandId());
        return entity.getId();
    }

    @Override
    public int deleteByBrandId(String brandId) {
        if (StrUtil.isBlank(brandId)) {
            return 0;
        }
        int rows = brandConfigMapper.delete(new LambdaQueryWrapper<ScmBrandConfigEntity>()
                .eq(ScmBrandConfigEntity::getBrandId, brandId));
        if (rows > 0) {
            indexPublisher.publish(brandId);
        }
        return rows;
    }

    @Override
    public int updateById(ScmBrandConfigEntity entity) {
        int rows = brandConfigMapper.updateById(entity);
        if (rows > 0) {
            indexPublisher.publish(entity.getBrandId());
        }
        return rows;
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
    public List<ScmBrandConfigEntity> listByBrandIdSet(Collection<String> brandIdSet) {
        if (null == brandIdSet || brandIdSet.isEmpty()) {
            return List.of();
        }
        return brandConfigMapper.selectList(new LambdaQueryWrapper<ScmBrandConfigEntity>()
                .in(ScmBrandConfigEntity::getBrandId, brandIdSet));
    }

    @Override
    public IPage<ScmBrandConfigEntity> selectPage(ScmBrandConfigQueryPageInputDto inputDto,
                                                  Collection<String> backCategoryIdIn) {
        Page<ScmBrandConfigEntity> page = new Page<>(inputDto.getCurrent(), inputDto.getSize());
        return brandConfigMapper.selectPage(inputDto, backCategoryIdIn, page);
    }
}
