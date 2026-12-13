package com.machine.service.scm.attribute.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmBackCategoryAttributeValueRelationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

@Mapper
public interface ScmBackCategoryAttributeValueRelationMapper extends BaseMapper<ScmBackCategoryAttributeValueRelationEntity> {

    /**
     * 按属性值ID集合统计关联的后台分类数量
     */
    List<IdCountDto> countBackCategoryByAttributeValueIdSet(@Param("attributeValueIdSet") Collection<String> attributeValueIdSet);

}
