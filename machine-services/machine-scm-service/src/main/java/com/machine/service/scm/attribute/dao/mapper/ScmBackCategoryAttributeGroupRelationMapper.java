package com.machine.service.scm.attribute.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmBackCategoryAttributeGroupRelationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

@Mapper
public interface ScmBackCategoryAttributeGroupRelationMapper
        extends BaseMapper<ScmBackCategoryAttributeGroupRelationEntity> {

    /**
     * 按属性组ID集合统计关联的后台分类数量
     */
    List<IdCountDto> countByGroupIdSet(@Param("groupIdSet") Collection<String> groupIdSet);

    /**
     * 按后台分类ID集合统计关联的属性组数量
     */
    List<IdCountDto> countByBackCategoryIdSet(@Param("backCategoryIdSet") Collection<String> backCategoryIdSet);
}
