package com.machine.service.scm.attribute.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.scm.attribute.dto.input.ScmAttributeQueryPageInputDto;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmAttributeEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Set;

@Mapper
public interface ScmAttributeMapper extends BaseMapper<ScmAttributeEntity> {

    Page<ScmAttributeEntity> selectPage(@Param("inputDto") ScmAttributeQueryPageInputDto inputDto,
                                        @Param("backCategoryIdIn") Set<String> backCategoryIdIn,
                                        IPage<ScmAttributeEntity> page);

}