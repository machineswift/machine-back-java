package com.machine.service.scm.product.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.service.scm.product.dao.IScmProductAttributeValueDao;
import com.machine.service.scm.product.dao.mapper.ScmProductAttributeValueMapper;
import com.machine.service.scm.product.dao.mapper.entity.ScmProductAttributeValueEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ScmProductAttributeValueDaoImpl implements IScmProductAttributeValueDao {

    @Autowired
    private ScmProductAttributeValueMapper productAttributeValueMapper;

    @Override
    public String insert(ScmProductAttributeValueEntity entity) {
        productAttributeValueMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return productAttributeValueMapper.deleteById(id);
    }

    @Override
    public int update(ScmProductAttributeValueEntity entity) {
        return productAttributeValueMapper.updateById(entity);
    }

    @Override
    public ScmProductAttributeValueEntity getById(String id) {
        return productAttributeValueMapper.selectById(id);
    }

    @Override
    public List<ScmProductAttributeValueEntity> listByProductId(String productId) {
        if (StrUtil.isBlank(productId)) {
            return List.of();
        }
        return productAttributeValueMapper.selectList(new LambdaQueryWrapper<ScmProductAttributeValueEntity>()
                .eq(ScmProductAttributeValueEntity::getProductId, productId)
                .orderByDesc(ScmProductAttributeValueEntity::getSort)
        );
    }

    @Override
    public long countByAttributeValueId(String attributeValueId) {
        if (StrUtil.isBlank(attributeValueId)) {
            return 0L;
        }
        return productAttributeValueMapper.selectCount(new LambdaQueryWrapper<ScmProductAttributeValueEntity>()
                .eq(ScmProductAttributeValueEntity::getAttributeValueId, attributeValueId)
        );
    }

    @Override
    public long countByAttributeId(String attributeId) {
        if (StrUtil.isBlank(attributeId)) {
            return 0L;
        }
        return productAttributeValueMapper.selectCount(new LambdaQueryWrapper<ScmProductAttributeValueEntity>()
                .eq(ScmProductAttributeValueEntity::getAttributeId, attributeId)
        );
    }

    @Override
    public int deleteByProductId(String productId) {
        if (StrUtil.isBlank(productId)) {
            return 0;
        }
        return productAttributeValueMapper.delete(new LambdaQueryWrapper<ScmProductAttributeValueEntity>()
                .eq(ScmProductAttributeValueEntity::getProductId, productId)
        );
    }
}
