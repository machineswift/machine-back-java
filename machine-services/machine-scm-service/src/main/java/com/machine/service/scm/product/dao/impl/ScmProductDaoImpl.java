package com.machine.service.scm.product.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.scm.product.dto.input.ScmProductQueryPageInputDto;
import com.machine.service.scm.product.dao.IScmProductDao;
import com.machine.service.scm.product.dao.mapper.ScmProductMapper;
import com.machine.service.scm.product.dao.mapper.entity.ScmProductEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public class ScmProductDaoImpl implements IScmProductDao {

    @Autowired
    private ScmProductMapper productMapper;

    @Override
    public String insert(ScmProductEntity entity) {
        productMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return productMapper.deleteById(id);
    }

    @Override
    public int update(ScmProductEntity entity) {
        return productMapper.updateById(entity);
    }

    @Override
    public int updateFreightTemplateId(String id, String freightTemplateId) {
        return productMapper.update(null, new LambdaUpdateWrapper<ScmProductEntity>()
                .eq(ScmProductEntity::getId, id)
                .set(ScmProductEntity::getFreightTemplateId, freightTemplateId));
    }

    @Override
    public ScmProductEntity getById(String id) {
        return productMapper.selectById(id);
    }

    @Override
    public ScmProductEntity getBySpuIdAndMerchantId(String spuId, String merchantId) {
        if (StrUtil.isBlank(spuId) || StrUtil.isBlank(merchantId)) {
            return null;
        }
        return productMapper.selectOne(new LambdaQueryWrapper<ScmProductEntity>()
                .eq(ScmProductEntity::getSpuId, spuId)
                .eq(ScmProductEntity::getMerchantId, merchantId)
        );
    }

    @Override
    public ScmProductEntity getByMerchantIdAndCode(String merchantId, String code) {
        if (StrUtil.isBlank(merchantId) || StrUtil.isBlank(code)) {
            return null;
        }
        return productMapper.selectOne(new LambdaQueryWrapper<ScmProductEntity>()
                .eq(ScmProductEntity::getMerchantId, merchantId)
                .eq(ScmProductEntity::getCode, code)
        );
    }

    @Override
    public long countByMerchantIdAndCode(String merchantId, String code) {
        if (StrUtil.isBlank(merchantId) || StrUtil.isBlank(code)) {
            return 0L;
        }
        return productMapper.selectCount(new LambdaQueryWrapper<ScmProductEntity>()
                .eq(ScmProductEntity::getMerchantId, merchantId)
                .eq(ScmProductEntity::getCode, code)
        );
    }

    @Override
    public long countByFreightTemplateId(String freightTemplateId) {
        if (StrUtil.isBlank(freightTemplateId)) {
            return 0L;
        }
        return productMapper.selectCount(new LambdaQueryWrapper<ScmProductEntity>()
                .eq(ScmProductEntity::getFreightTemplateId, freightTemplateId)
        );
    }

    @Override
    public long countBySpuId(String spuId) {
        if (StrUtil.isBlank(spuId)) {
            return 0L;
        }
        return productMapper.selectCount(new LambdaQueryWrapper<ScmProductEntity>()
                .eq(ScmProductEntity::getSpuId, spuId)
        );
    }

    @Override
    public List<ScmProductEntity> listByMerchantId(String merchantId) {
        if (StrUtil.isBlank(merchantId)) {
            return List.of();
        }
        return productMapper.selectList(new LambdaQueryWrapper<ScmProductEntity>()
                .eq(ScmProductEntity::getMerchantId, merchantId)
                .orderByDesc(ScmProductEntity::getSort)
        );
    }

    @Override
    public List<ScmProductEntity> listByIdSet(Set<String> idSet) {
        if (CollectionUtil.isEmpty(idSet)) {
            return List.of();
        }
        return productMapper.selectByIds(idSet);
    }

    @Override
    public IPage<ScmProductEntity> selectPage(ScmProductQueryPageInputDto inputDto, Set<String> spuIdIn) {
        Page<ScmProductEntity> page = new Page<>(inputDto.getCurrent(), inputDto.getSize());
        return productMapper.selectPage(inputDto, spuIdIn, page);
    }
}
