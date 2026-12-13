package com.machine.service.scm.brand.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.brand.dao.entity.ScmBackCategoryBrandRelationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Mapper
public interface ScmBackCategoryBrandRelationMapper extends BaseMapper<ScmBackCategoryBrandRelationEntity> {

    /**
     * 查询关联了指定后台分类集合的品牌ID集合（去重）
     */
    Set<String> selectBrandIdSetByBackCategoryIdSet(@Param("backCategoryIdSet") Collection<String> backCategoryIdSet);

    /**
     * 按品牌ID集合统计关联的后台分类数量
     */
    List<IdCountDto> countBackCategoryByBrandIdSet(@Param("brandIdSet") Collection<String> brandIdSet);

    /**
     * 按后台分类ID集合统计关联的品牌数量
     */
    List<IdCountDto> countBrandByBackCategoryIdSet(@Param("backCategoryIdSet") Collection<String> backCategoryIdSet);

    /**
     * 统计指定后台分类集合关联的品牌关系数量
     */
    long countByBackCategoryIdSet(@Param("backCategoryIdSet") Collection<String> backCategoryIdSet);
}
