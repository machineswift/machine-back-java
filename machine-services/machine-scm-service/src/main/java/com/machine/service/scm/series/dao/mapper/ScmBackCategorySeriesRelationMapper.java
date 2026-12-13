package com.machine.service.scm.series.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.series.dao.entity.ScmBackCategorySeriesRelationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

@Mapper
public interface ScmBackCategorySeriesRelationMapper extends BaseMapper<ScmBackCategorySeriesRelationEntity> {

    List<IdCountDto> countBySeriesIdSet(@Param("seriesIdSet") Collection<String> seriesIdSet);
}
