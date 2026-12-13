package com.machine.service.scm.product.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.scm.product.dto.input.ScmSpuQueryPageInputDto;
import com.machine.service.scm.product.dao.mapper.entity.ScmSpuEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Set;

@Mapper
public interface ScmSpuMapper extends BaseMapper<ScmSpuEntity> {

    IPage<ScmSpuEntity> selectPage(@Param("inputDto") ScmSpuQueryPageInputDto inputDto,
                                   @Param("categoryIdIn") Set<String> categoryIdIn,
                                   IPage<ScmSpuEntity> page);

}
