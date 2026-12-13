package com.machine.service.scm.series.dao;

import com.machine.client.scm.series.dto.input.ScmSeriesQueryListInputDto;
import com.machine.service.scm.series.dao.entity.ScmSeriesEntity;

import java.util.Collection;
import java.util.List;

public interface IScmSeriesDao {

    String insert(ScmSeriesEntity entity);

    int deleteById(String id);

    int updateById(ScmSeriesEntity entity);

    ScmSeriesEntity getById(String id);

    ScmSeriesEntity getByBrandIdAndName(String brandId, String name);

    List<ScmSeriesEntity> list(ScmSeriesQueryListInputDto inputDto, Collection<String> backCategoryIdIn);

    List<ScmSeriesEntity> listByIdSet(Collection<String> idSet);

    long countByNameExcludeId(String brandId, String name, String excludeId);

    /**
     * 按品牌ID统计系列数量（品牌配置删除前的关联校验使用）
     */
    long countByBrandId(String brandId);
}
