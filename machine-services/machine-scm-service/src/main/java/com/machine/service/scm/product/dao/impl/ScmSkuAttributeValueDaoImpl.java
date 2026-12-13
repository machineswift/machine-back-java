package com.machine.service.scm.product.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.service.scm.product.dao.IScmSkuAttributeValueDao;
import com.machine.service.scm.product.dao.mapper.ScmSkuAttributeValueMapper;
import com.machine.service.scm.product.dao.mapper.entity.ScmSkuAttributeValueEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ScmSkuAttributeValueDaoImpl implements IScmSkuAttributeValueDao {

    @Autowired
    private ScmSkuAttributeValueMapper skuAttributeValueMapper;

    @Override
    public String insert(ScmSkuAttributeValueEntity entity) {
        skuAttributeValueMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return skuAttributeValueMapper.deleteById(id);
    }

    @Override
    public int update(ScmSkuAttributeValueEntity entity) {
        return skuAttributeValueMapper.updateById(entity);
    }

    @Override
    public ScmSkuAttributeValueEntity getById(String id) {
        return skuAttributeValueMapper.selectById(id);
    }

    @Override
    public List<ScmSkuAttributeValueEntity> listBySkuId(String skuId) {
        if (StrUtil.isBlank(skuId)) {
            return List.of();
        }
        return skuAttributeValueMapper.selectList(new LambdaQueryWrapper<ScmSkuAttributeValueEntity>()
                .eq(ScmSkuAttributeValueEntity::getSkuId, skuId)
                .orderByDesc(ScmSkuAttributeValueEntity::getSort)
        );
    }

    @Override
    public long countByAttributeValueId(String attributeValueId) {
        if (StrUtil.isBlank(attributeValueId)) {
            return 0L;
        }
        return skuAttributeValueMapper.selectCount(new LambdaQueryWrapper<ScmSkuAttributeValueEntity>()
                .eq(ScmSkuAttributeValueEntity::getAttributeValueId, attributeValueId)
        );
    }

    @Override
    public long countByAttributeId(String attributeId) {
        if (StrUtil.isBlank(attributeId)) {
            return 0L;
        }
        return skuAttributeValueMapper.selectCount(new LambdaQueryWrapper<ScmSkuAttributeValueEntity>()
                .eq(ScmSkuAttributeValueEntity::getAttributeId, attributeId)
        );
    }

    @Override
    public int deleteBySkuId(String skuId) {
        if (StrUtil.isBlank(skuId)) {
            return 0;
        }
        return skuAttributeValueMapper.delete(new LambdaQueryWrapper<ScmSkuAttributeValueEntity>()
                .eq(ScmSkuAttributeValueEntity::getSkuId, skuId)
        );
    }
}
