package com.machine.service.scm.attribute.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmAttributeGroupAttributeRelationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Mapper
public interface ScmAttributeGroupAttributeRelationMapper extends BaseMapper<ScmAttributeGroupAttributeRelationEntity> {

    int deleteByGroupId(@Param("groupId") String groupId);

    int deleteByAttributeId(@Param("attributeId") String attributeId);

    int countByGroupAndAttribute(@Param("groupId") String groupId, @Param("attributeId") String attributeId);

    /**
     * 按属性组ID集合统计关联的属性数量
     */
    List<IdCountDto> countAttributeByGroupIdSet(@Param("groupIdSet") Collection<String> groupIdSet);

    /**
     * 按属性ID集合统计关联的属性组数量
     */
    List<IdCountDto> countAttributeByAttributeIdSet(@Param("attributeIdSet") Collection<String> attributeIdSet);

    List<String> listAttributeIdByGroupId(@Param("groupId") String groupId);

    List<ScmAttributeGroupAttributeRelationEntity> listByGroupIdSet(@Param("groupIdSet") Set<String> groupIdSet);

    List<ScmAttributeGroupAttributeRelationEntity> listByAttributeIdSet(@Param("attributeIdSet") Set<String> attributeIdSet);
}