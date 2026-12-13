package com.machine.service.scm.product.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.service.scm.product.dao.IScmSkuSnDao;
import com.machine.service.scm.product.dao.mapper.ScmSkuSnMapper;
import com.machine.service.scm.product.dao.mapper.entity.ScmSkuSnEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ScmSkuSnDaoImpl implements IScmSkuSnDao {

    @Autowired
    private ScmSkuSnMapper skuSnMapper;

    @Override
    public String insert(ScmSkuSnEntity entity) {
        skuSnMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return skuSnMapper.deleteById(id);
    }

    @Override
    public int update(ScmSkuSnEntity entity) {
        return skuSnMapper.updateById(entity);
    }

    @Override
    public ScmSkuSnEntity getById(String id) {
        return skuSnMapper.selectById(id);
    }

    @Override
    public List<ScmSkuSnEntity> listBySkuId(String skuId) {
        if (StrUtil.isBlank(skuId)) {
            return List.of();
        }
        return skuSnMapper.selectList(new LambdaQueryWrapper<ScmSkuSnEntity>()
                .eq(ScmSkuSnEntity::getSkuId, skuId)
                .orderByDesc(ScmSkuSnEntity::getCreateTime)
        );
    }

    @Override
    public int deleteBySkuId(String skuId) {
        if (StrUtil.isBlank(skuId)) {
            return 0;
        }
        return skuSnMapper.delete(new LambdaQueryWrapper<ScmSkuSnEntity>()
                .eq(ScmSkuSnEntity::getSkuId, skuId)
        );
    }

    @Override
    public ScmSkuSnEntity getByCode(String code) {        if (StrUtil.isBlank(code)) {
            return null;
        }
        return skuSnMapper.selectOne(new LambdaQueryWrapper<ScmSkuSnEntity>()
                .eq(ScmSkuSnEntity::getCode, code)
        );
    }
}
