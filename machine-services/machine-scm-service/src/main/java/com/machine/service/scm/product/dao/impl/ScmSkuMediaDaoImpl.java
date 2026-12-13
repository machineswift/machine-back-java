package com.machine.service.scm.product.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.service.scm.product.dao.IScmSkuMediaDao;
import com.machine.service.scm.product.dao.mapper.ScmSkuMediaMapper;
import com.machine.service.scm.product.dao.mapper.entity.ScmSkuMediaEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ScmSkuMediaDaoImpl implements IScmSkuMediaDao {

    @Autowired
    private ScmSkuMediaMapper skuMediaMapper;

    @Override
    public String insert(ScmSkuMediaEntity entity) {
        skuMediaMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return skuMediaMapper.deleteById(id);
    }

    @Override
    public int update(ScmSkuMediaEntity entity) {
        return skuMediaMapper.updateById(entity);
    }

    @Override
    public ScmSkuMediaEntity getById(String id) {
        return skuMediaMapper.selectById(id);
    }

    @Override
    public List<ScmSkuMediaEntity> listBySkuId(String skuId) {
        if (StrUtil.isBlank(skuId)) {
            return List.of();
        }
        return skuMediaMapper.selectList(new LambdaQueryWrapper<ScmSkuMediaEntity>()
                .eq(ScmSkuMediaEntity::getSkuId, skuId)
                .orderByAsc(ScmSkuMediaEntity::getCreateTime)
        );
    }

    @Override
    public int deleteBySkuId(String skuId) {
        if (StrUtil.isBlank(skuId)) {
            return 0;
        }
        return skuMediaMapper.delete(new LambdaQueryWrapper<ScmSkuMediaEntity>()
                .eq(ScmSkuMediaEntity::getSkuId, skuId)
        );
    }
}
