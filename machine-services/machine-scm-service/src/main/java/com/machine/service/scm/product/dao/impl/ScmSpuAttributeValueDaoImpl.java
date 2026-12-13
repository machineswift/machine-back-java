package com.machine.service.scm.product.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.service.scm.product.dao.IScmSpuAttributeValueDao;
import com.machine.service.scm.product.dao.mapper.ScmSpuAttributeValueMapper;
import com.machine.service.scm.product.dao.mapper.entity.ScmSpuAttributeValueEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ScmSpuAttributeValueDaoImpl implements IScmSpuAttributeValueDao {

    @Autowired
    private ScmSpuAttributeValueMapper spuAttributeValueMapper;

    @Override
    public String insert(ScmSpuAttributeValueEntity entity) {
        spuAttributeValueMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return spuAttributeValueMapper.deleteById(id);
    }

    @Override
    public int update(ScmSpuAttributeValueEntity entity) {
        return spuAttributeValueMapper.updateById(entity);
    }

    @Override
    public ScmSpuAttributeValueEntity getById(String id) {
        return spuAttributeValueMapper.selectById(id);
    }

    @Override
    public List<ScmSpuAttributeValueEntity> listBySpuId(String spuId) {
        if (StrUtil.isBlank(spuId)) {
            return List.of();
        }
        return spuAttributeValueMapper.selectList(new LambdaQueryWrapper<ScmSpuAttributeValueEntity>()
                .eq(ScmSpuAttributeValueEntity::getSpuId, spuId)
                .orderByDesc(ScmSpuAttributeValueEntity::getSort)
        );
    }

    @Override
    public long countByAttributeValueId(String attributeValueId) {
        if (StrUtil.isBlank(attributeValueId)) {
            return 0L;
        }
        return spuAttributeValueMapper.selectCount(new LambdaQueryWrapper<ScmSpuAttributeValueEntity>()
                .eq(ScmSpuAttributeValueEntity::getAttributeValueId, attributeValueId)
        );
    }

    @Override
    public long countByAttributeId(String attributeId) {
        if (StrUtil.isBlank(attributeId)) {
            return 0L;
        }
        return spuAttributeValueMapper.selectCount(new LambdaQueryWrapper<ScmSpuAttributeValueEntity>()
                .eq(ScmSpuAttributeValueEntity::getAttributeId, attributeId)
        );
    }

    @Override
    public int deleteBySpuId(String spuId) {
        if (StrUtil.isBlank(spuId)) {
            return 0;
        }
        return spuAttributeValueMapper.delete(new LambdaQueryWrapper<ScmSpuAttributeValueEntity>()
                .eq(ScmSpuAttributeValueEntity::getSpuId, spuId)
        );
    }
}
