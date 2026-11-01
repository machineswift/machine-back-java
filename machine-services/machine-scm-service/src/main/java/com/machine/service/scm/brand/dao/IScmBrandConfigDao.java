package com.machine.service.scm.brand.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigQueryPageInputDto;
import com.machine.service.scm.brand.dao.entity.ScmBrandConfigEntity;

import java.util.Collection;

public interface IScmBrandConfigDao {

    String insert(ScmBrandConfigEntity entity);

    int deleteById(String id);

    int updateById(ScmBrandConfigEntity entity);

    ScmBrandConfigEntity getById(String id);

    ScmBrandConfigEntity getByBrandId(String brandId);

    IPage<ScmBrandConfigEntity> selectPage(ScmBrandConfigQueryPageInputDto inputDto,
                                          Collection<String> backCategoryIdIn);
}
