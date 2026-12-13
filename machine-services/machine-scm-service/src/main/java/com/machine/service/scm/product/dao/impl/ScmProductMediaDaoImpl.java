package com.machine.service.scm.product.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.service.scm.product.dao.IScmProductMediaDao;
import com.machine.service.scm.product.dao.mapper.ScmProductMediaMapper;
import com.machine.service.scm.product.dao.mapper.entity.ScmProductMediaEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ScmProductMediaDaoImpl implements IScmProductMediaDao {

    @Autowired
    private ScmProductMediaMapper productMediaMapper;

    @Override
    public String insert(ScmProductMediaEntity entity) {
        productMediaMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return productMediaMapper.deleteById(id);
    }

    @Override
    public int update(ScmProductMediaEntity entity) {
        return productMediaMapper.updateById(entity);
    }

    @Override
    public ScmProductMediaEntity getById(String id) {
        return productMediaMapper.selectById(id);
    }

    @Override
    public List<ScmProductMediaEntity> listByProductId(String productId) {
        if (StrUtil.isBlank(productId)) {
            return List.of();
        }
        return productMediaMapper.selectList(new LambdaQueryWrapper<ScmProductMediaEntity>()
                .eq(ScmProductMediaEntity::getProductId, productId)
                .orderByAsc(ScmProductMediaEntity::getCreateTime)
        );
    }

    @Override
    public int deleteByProductId(String productId) {
        if (StrUtil.isBlank(productId)) {
            return 0;
        }
        return productMediaMapper.delete(new LambdaQueryWrapper<ScmProductMediaEntity>()
                .eq(ScmProductMediaEntity::getProductId, productId)
        );
    }
}
