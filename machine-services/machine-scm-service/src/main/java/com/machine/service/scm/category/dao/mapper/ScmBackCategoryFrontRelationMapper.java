package com.machine.service.scm.category.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.category.dao.mapper.entity.ScmBackCategoryFrontRelationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

@Mapper
public interface ScmBackCategoryFrontRelationMapper extends BaseMapper<ScmBackCategoryFrontRelationEntity> {

    /**
     * 按前台分类ID集合统计关联的后台分类数量
     */
    List<IdCountDto> countBackCategoryByFrontCategoryIdSet(@Param("frontCategoryIdSet") Collection<String> frontCategoryIdSet);

    /**
     * 按后台分类ID集合统计关联的前台分类数量
     */
    List<IdCountDto> countFrontCategoryByBackCategoryIdSet(@Param("backCategoryIdSet") Collection<String> backCategoryIdSet);

}