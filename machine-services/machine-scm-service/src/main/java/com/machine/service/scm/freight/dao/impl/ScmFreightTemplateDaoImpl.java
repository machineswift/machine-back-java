package com.machine.service.scm.freight.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateQueryPageInputDto;
import com.machine.service.scm.freight.dao.IScmFreightTemplateDao;
import com.machine.service.scm.freight.dao.mapper.ScmFreightTemplateMapper;
import com.machine.service.scm.freight.dao.mapper.entity.ScmFreightTemplateEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ScmFreightTemplateDaoImpl implements IScmFreightTemplateDao {

    @Autowired
    private ScmFreightTemplateMapper freightTemplateMapper;

    @Override
    public String insert(ScmFreightTemplateEntity entity) {
        freightTemplateMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return freightTemplateMapper.deleteById(id);
    }

    @Override
    public int update(ScmFreightTemplateEntity entity) {
        return freightTemplateMapper.updateById(entity);
    }

    @Override
    public ScmFreightTemplateEntity getById(String id) {
        return freightTemplateMapper.selectById(id);
    }

    @Override
    public List<ScmFreightTemplateEntity> listByMerchantId(String merchantId) {
        if (StrUtil.isBlank(merchantId)) {
            return List.of();
        }
        return freightTemplateMapper.selectList(new LambdaQueryWrapper<ScmFreightTemplateEntity>()
                .eq(ScmFreightTemplateEntity::getMerchantId, merchantId)
                .orderByDesc(ScmFreightTemplateEntity::getSort)
        );
    }

    @Override
    public long countByMerchantIdAndName(String merchantId, String name) {
        if (StrUtil.isBlank(merchantId) || StrUtil.isBlank(name)) {
            return 0L;
        }
        return freightTemplateMapper.selectCount(new LambdaQueryWrapper<ScmFreightTemplateEntity>()
                .eq(ScmFreightTemplateEntity::getMerchantId, merchantId)
                .eq(ScmFreightTemplateEntity::getName, name)
        );
    }

    @Override
    public ScmFreightTemplateEntity getByMerchantIdAndName(String merchantId, String name) {
        if (StrUtil.isBlank(merchantId) || StrUtil.isBlank(name)) {
            return null;
        }
        return freightTemplateMapper.selectOne(new LambdaQueryWrapper<ScmFreightTemplateEntity>()
                .eq(ScmFreightTemplateEntity::getMerchantId, merchantId)
                .eq(ScmFreightTemplateEntity::getName, name)
        );
    }

    @Override
    public ScmFreightTemplateEntity getDefaultByMerchantId(String merchantId) {
        if (StrUtil.isBlank(merchantId)) {
            return null;
        }
        return freightTemplateMapper.selectOne(new LambdaQueryWrapper<ScmFreightTemplateEntity>()
                .eq(ScmFreightTemplateEntity::getMerchantId, merchantId)
                .eq(ScmFreightTemplateEntity::getDefaultFlag, true)
                .orderByDesc(ScmFreightTemplateEntity::getSort)
        );
    }

    @Override
    public int clearDefaultFlag(String merchantId) {
        if (StrUtil.isBlank(merchantId)) {
            return 0;
        }
        return freightTemplateMapper.update(null, new LambdaUpdateWrapper<ScmFreightTemplateEntity>()
                .eq(ScmFreightTemplateEntity::getMerchantId, merchantId)
                .eq(ScmFreightTemplateEntity::getDefaultFlag, true)
                .set(ScmFreightTemplateEntity::getDefaultFlag, false)
                .set(ScmFreightTemplateEntity::getUpdateTime, System.currentTimeMillis())
        );
    }

    @Override
    public IPage<ScmFreightTemplateEntity> selectPage(ScmFreightTemplateQueryPageInputDto inputDto) {
        Page<ScmFreightTemplateEntity> page = new Page<>(inputDto.getCurrent(), inputDto.getSize());
        return freightTemplateMapper.selectPage(inputDto, page);
    }
}
