package com.machine.service.scm.series.dao;

import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.series.dao.entity.ScmBackCategorySeriesRelationEntity;

import java.util.Collection;
import java.util.List;

public interface IScmBackCategorySeriesRelationDao {

    void insertBatch(List<ScmBackCategorySeriesRelationEntity> entityList);

    int deleteBySeriesId(String seriesId);

    List<ScmBackCategorySeriesRelationEntity> listBySeriesId(String seriesId);

    long countBySeriesId(String seriesId);

    List<IdCountDto> countBySeriesIdSet(Collection<String> seriesIdSet);

    long countByBackCategoryIdSet(Collection<String> backCategoryIdSet);
}
