package com.machine.service.scm.product.dao;

import com.machine.service.scm.product.dao.mapper.entity.ScmSpuMediaEntity;

import java.util.List;

public interface IScmSpuMediaDao {

    String insert(ScmSpuMediaEntity entity);

    int deleteById(String id);

    int update(ScmSpuMediaEntity entity);

    ScmSpuMediaEntity getById(String id);

    List<ScmSpuMediaEntity> listBySpuId(String spuId);

    int deleteBySpuId(String spuId);
}
