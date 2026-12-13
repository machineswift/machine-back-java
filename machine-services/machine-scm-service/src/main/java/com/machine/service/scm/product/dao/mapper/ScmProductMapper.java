package com.machine.service.scm.product.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.scm.product.dto.input.ScmProductQueryPageInputDto;
import com.machine.service.scm.product.dao.mapper.entity.ScmProductEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Set;

@Mapper
public interface ScmProductMapper extends BaseMapper<ScmProductEntity> {

    IPage<ScmProductEntity> selectPage(@Param("inputDto") ScmProductQueryPageInputDto inputDto,
                                       @Param("spuIdIn") Set<String> spuIdIn,
                                       IPage<ScmProductEntity> page);

}
