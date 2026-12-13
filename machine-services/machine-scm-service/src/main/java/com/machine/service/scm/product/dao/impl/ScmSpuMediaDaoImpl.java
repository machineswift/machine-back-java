package com.machine.service.scm.product.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.service.scm.product.dao.IScmSpuMediaDao;
import com.machine.service.scm.product.dao.mapper.ScmSpuMediaMapper;
import com.machine.service.scm.product.dao.mapper.entity.ScmSpuMediaEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ScmSpuMediaDaoImpl implements IScmSpuMediaDao {

    @Autowired
    private ScmSpuMediaMapper spuMediaMapper;

    @Override
    public String insert(ScmSpuMediaEntity entity) {
        spuMediaMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return spuMediaMapper.deleteById(id);
    }

    @Override
    public int update(ScmSpuMediaEntity entity) {
        return spuMediaMapper.updateById(entity);
    }

    @Override
    public ScmSpuMediaEntity getById(String id) {
        return spuMediaMapper.selectById(id);
    }

    @Override
    public List<ScmSpuMediaEntity> listBySpuId(String spuId) {
        if (StrUtil.isBlank(spuId)) {
            return List.of();
        }
        return spuMediaMapper.selectList(new LambdaQueryWrapper<ScmSpuMediaEntity>()
                .eq(ScmSpuMediaEntity::getSpuId, spuId)
                .orderByAsc(ScmSpuMediaEntity::getCreateTime)
        );
    }

    @Override
    public int deleteBySpuId(String spuId) {
        if (StrUtil.isBlank(spuId)) {
            return 0;
        }
        return spuMediaMapper.delete(new LambdaQueryWrapper<ScmSpuMediaEntity>()
                .eq(ScmSpuMediaEntity::getSpuId, spuId)
        );
    }
}
