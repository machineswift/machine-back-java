package com.machine.service.scm.product.dao;

import com.machine.service.scm.product.dao.mapper.entity.ScmSkuSnEntity;

import java.util.List;

public interface IScmSkuSnDao {

    String insert(ScmSkuSnEntity entity);

    int deleteById(String id);

    int update(ScmSkuSnEntity entity);

    ScmSkuSnEntity getById(String id);

    List<ScmSkuSnEntity> listBySkuId(String skuId);

    int deleteBySkuId(String skuId);

    ScmSkuSnEntity getByCode(String code);
}
