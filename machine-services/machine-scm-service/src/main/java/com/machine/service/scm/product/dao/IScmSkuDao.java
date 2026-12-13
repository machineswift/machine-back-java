package com.machine.service.scm.product.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.scm.product.dto.input.ScmSkuQueryPageInputDto;
import com.machine.service.scm.product.dao.mapper.entity.ScmSkuEntity;

import java.util.List;

public interface IScmSkuDao {

    String insert(ScmSkuEntity entity);

    int deleteById(String id);

    int update(ScmSkuEntity entity);

    ScmSkuEntity getById(String id);

    List<ScmSkuEntity> listByProductId(String productId);

    ScmSkuEntity getByProductIdAndCode(String productId, String code);

    ScmSkuEntity getByProductIdAndSpecSign(String productId, String specSign);

    long countByProductIdAndCode(String productId, String code);

    long countByProductIdAndSpecSign(String productId, String specSign);

    IPage<ScmSkuEntity> selectPage(ScmSkuQueryPageInputDto inputDto);
}
