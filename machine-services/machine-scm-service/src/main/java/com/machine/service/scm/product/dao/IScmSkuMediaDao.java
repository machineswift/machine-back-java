package com.machine.service.scm.product.dao;

import com.machine.service.scm.product.dao.mapper.entity.ScmSkuMediaEntity;

import java.util.List;

public interface IScmSkuMediaDao {

    String insert(ScmSkuMediaEntity entity);

    int deleteById(String id);

    int update(ScmSkuMediaEntity entity);

    ScmSkuMediaEntity getById(String id);

    List<ScmSkuMediaEntity> listBySkuId(String skuId);

    int deleteBySkuId(String skuId);
}
