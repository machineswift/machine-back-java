package com.machine.service.scm.product.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.scm.product.dto.input.ScmSkuQueryPageInputDto;
import com.machine.service.scm.product.dao.mapper.entity.ScmSkuEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ScmSkuMapper extends BaseMapper<ScmSkuEntity> {

    IPage<ScmSkuEntity> selectPage(@Param("inputDto") ScmSkuQueryPageInputDto inputDto,
                                   IPage<ScmSkuEntity> page);

}
