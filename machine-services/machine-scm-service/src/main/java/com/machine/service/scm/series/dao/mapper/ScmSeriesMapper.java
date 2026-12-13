package com.machine.service.scm.series.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.machine.client.scm.series.dto.input.ScmSeriesQueryListInputDto;
import com.machine.service.scm.series.dao.entity.ScmSeriesEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

@Mapper
public interface ScmSeriesMapper extends BaseMapper<ScmSeriesEntity> {

    List<ScmSeriesEntity> selectSeriesList(@Param("inputDto") ScmSeriesQueryListInputDto inputDto,
                                           @Param("backCategoryIdIn") Collection<String> backCategoryIdIn);
}
