package com.machine.service.scm.brand.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigQueryPageInputDto;
import com.machine.service.scm.brand.dao.entity.ScmBrandConfigEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;

@Mapper
public interface ScmBrandConfigMapper extends BaseMapper<ScmBrandConfigEntity> {

    IPage<ScmBrandConfigEntity> selectPage(@Param("inputDto") ScmBrandConfigQueryPageInputDto inputDto,
                                           @Param("backCategoryIdIn") Collection<String> backCategoryIdIn,
                                           IPage<ScmBrandConfigEntity> page);
}
