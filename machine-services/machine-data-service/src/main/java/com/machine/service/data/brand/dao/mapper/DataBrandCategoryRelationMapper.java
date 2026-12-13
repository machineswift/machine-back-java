package com.machine.service.data.brand.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.machine.service.data.brand.dao.mapper.entity.DataBrandCategoryRelationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.Set;

@Mapper
public interface DataBrandCategoryRelationMapper extends BaseMapper<DataBrandCategoryRelationEntity> {

    /**
     * 查询关联了指定分类集合的品牌ID集合（去重）
     */
    Set<String> selectBrandIdSetByCategoryIdSet(@Param("categoryIdSet") Collection<String> categoryIdSet);
}
