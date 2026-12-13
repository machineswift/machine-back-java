package com.machine.service.scm.brand.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigQueryPageInputDto;
import com.machine.service.scm.brand.dao.entity.ScmBrandConfigEntity;

import java.util.Collection;
import java.util.List;

public interface IScmBrandConfigDao {

    String insert(ScmBrandConfigEntity entity);

    int deleteByBrandId(String brandId);

    int updateById(ScmBrandConfigEntity entity);

    ScmBrandConfigEntity getById(String id);

    ScmBrandConfigEntity getByBrandId(String brandId);

    /**
     * 按品牌ID集合批量查询
     */
    List<ScmBrandConfigEntity> listByBrandIdSet(Collection<String> brandIdSet);

    IPage<ScmBrandConfigEntity> selectPage(ScmBrandConfigQueryPageInputDto inputDto,
                                          Collection<String> backCategoryIdIn);
}
