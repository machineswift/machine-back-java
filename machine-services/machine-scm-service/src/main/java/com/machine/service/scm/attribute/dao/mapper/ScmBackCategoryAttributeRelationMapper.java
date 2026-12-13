package com.machine.service.scm.attribute.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmBackCategoryAttributeRelationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

@Mapper
public interface ScmBackCategoryAttributeRelationMapper extends BaseMapper<ScmBackCategoryAttributeRelationEntity> {

    /**
     * 按后台分类ID集合统计关联的属性数量
     */
    List<IdCountDto> countAttributeByBackCategoryIdSet(@Param("backCategoryIdSet") Collection<String> backCategoryIdSet);

    /**
     * 按属性ID集合统计关联的后台分类数量
     */
    List<IdCountDto> countAttributeByAttributeIdSet(@Param("attributeIdSet") Collection<String> attributeIdSet);

}