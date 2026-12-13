package com.machine.service.scm.product.dao;

import com.machine.service.scm.product.dao.mapper.entity.ScmProductMediaEntity;

import java.util.List;

public interface IScmProductMediaDao {

    String insert(ScmProductMediaEntity entity);

    int deleteById(String id);

    int update(ScmProductMediaEntity entity);

    ScmProductMediaEntity getById(String id);

    List<ScmProductMediaEntity> listByProductId(String productId);

    int deleteByProductId(String productId);
}
