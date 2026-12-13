package com.machine.service.scm.product.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.scm.product.dto.input.ScmSkuQueryPageInputDto;
import com.machine.service.scm.product.dao.IScmSkuDao;
import com.machine.service.scm.product.dao.mapper.ScmSkuMapper;
import com.machine.service.scm.product.dao.mapper.entity.ScmSkuEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ScmSkuDaoImpl implements IScmSkuDao {

    @Autowired
    private ScmSkuMapper skuMapper;

    @Override
    public String insert(ScmSkuEntity entity) {
        skuMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return skuMapper.deleteById(id);
    }

    @Override
    public int update(ScmSkuEntity entity) {
        return skuMapper.updateById(entity);
    }

    @Override
    public ScmSkuEntity getById(String id) {
        return skuMapper.selectById(id);
    }

    @Override
    public List<ScmSkuEntity> listByProductId(String productId) {
        if (StrUtil.isBlank(productId)) {
            return List.of();
        }
        return skuMapper.selectList(new LambdaQueryWrapper<ScmSkuEntity>()
                .eq(ScmSkuEntity::getProductId, productId)
                .orderByDesc(ScmSkuEntity::getSort)
        );
    }

    @Override
    public ScmSkuEntity getByProductIdAndCode(String productId, String code) {
        if (StrUtil.isBlank(productId) || StrUtil.isBlank(code)) {
            return null;
        }
        return skuMapper.selectOne(new LambdaQueryWrapper<ScmSkuEntity>()
                .eq(ScmSkuEntity::getProductId, productId)
                .eq(ScmSkuEntity::getCode, code)
        );
    }

    @Override
    public ScmSkuEntity getByProductIdAndSpecSign(String productId, String specSign) {
        // specSign 为空串代表无销售属性的默认 SKU，需要参与唯一性校验
        if (StrUtil.isBlank(productId) || null == specSign) {
            return null;
        }
        return skuMapper.selectOne(new LambdaQueryWrapper<ScmSkuEntity>()
                .eq(ScmSkuEntity::getProductId, productId)
                .eq(ScmSkuEntity::getSpecSign, specSign)
        );
    }

    @Override
    public long countByProductIdAndCode(String productId, String code) {
        if (StrUtil.isBlank(productId) || StrUtil.isBlank(code)) {
            return 0L;
        }
        return skuMapper.selectCount(new LambdaQueryWrapper<ScmSkuEntity>()
                .eq(ScmSkuEntity::getProductId, productId)
                .eq(ScmSkuEntity::getCode, code)
        );
    }

    @Override
    public long countByProductIdAndSpecSign(String productId, String specSign) {
        // specSign 为空串代表无销售属性的默认 SKU，需要参与唯一性校验
        if (StrUtil.isBlank(productId) || null == specSign) {
            return 0L;
        }
        return skuMapper.selectCount(new LambdaQueryWrapper<ScmSkuEntity>()
                .eq(ScmSkuEntity::getProductId, productId)
                .eq(ScmSkuEntity::getSpecSign, specSign)
        );
    }

    @Override
    public IPage<ScmSkuEntity> selectPage(ScmSkuQueryPageInputDto inputDto) {
        Page<ScmSkuEntity> page = new Page<>(inputDto.getCurrent(), inputDto.getSize());
        return skuMapper.selectPage(inputDto, page);
    }
}
