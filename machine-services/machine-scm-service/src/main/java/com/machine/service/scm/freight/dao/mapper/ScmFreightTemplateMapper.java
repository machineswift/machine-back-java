package com.machine.service.scm.freight.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateQueryPageInputDto;
import com.machine.service.scm.freight.dao.mapper.entity.ScmFreightTemplateEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ScmFreightTemplateMapper extends BaseMapper<ScmFreightTemplateEntity> {

    IPage<ScmFreightTemplateEntity> selectPage(@Param("inputDto") ScmFreightTemplateQueryPageInputDto inputDto,
                                               IPage<ScmFreightTemplateEntity> page);

}
