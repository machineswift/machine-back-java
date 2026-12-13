package com.machine.service.scm.attribute.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.service.scm.attribute.dao.IScmBackCategoryAttributeValueRelationDao;
import com.machine.service.scm.attribute.dao.mapper.ScmBackCategoryAttributeValueRelationMapper;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmBackCategoryAttributeValueRelationEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Repository
public class ScmBackCategoryAttributeValueRelationDaoImpl implements IScmBackCategoryAttributeValueRelationDao {

    @Autowired
    private ScmBackCategoryAttributeValueRelationMapper relationMapper;

    @Override
    public void batchInsert(List<ScmBackCategoryAttributeValueRelationEntity> entityList) {
        if (CollectionUtil.isEmpty(entityList)) {
            return;
        }
        relationMapper.insert(entityList);
    }

    @Override
    public int deleteByAttributeValueId(String attributeValueId) {
        if (StrUtil.isBlank(attributeValueId)) {
            return 0;
        }
        Wrapper<ScmBackCategoryAttributeValueRelationEntity> wrapper =
                new LambdaQueryWrapper<ScmBackCategoryAttributeValueRelationEntity>()
                        .eq(ScmBackCategoryAttributeValueRelationEntity::getAttributeValueId, attributeValueId);
        return relationMapper.delete(wrapper);
    }

    @Override
    public int deleteByAttributeValueIdSetAndBackCategoryIdSet(Collection<String> attributeValueIdSet,
                                                               Collection<String> backCategoryIdSet) {
        if (CollectionUtil.isEmpty(attributeValueIdSet) || CollectionUtil.isEmpty(backCategoryIdSet)) {
            return 0;
        }
        Wrapper<ScmBackCategoryAttributeValueRelationEntity> wrapper =
                new LambdaQueryWrapper<ScmBackCategoryAttributeValueRelationEntity>()
                        .in(ScmBackCategoryAttributeValueRelationEntity::getAttributeValueId, attributeValueIdSet)
                        .in(ScmBackCategoryAttributeValueRelationEntity::getBackCategoryId, backCategoryIdSet);
        return relationMapper.delete(wrapper);
    }

    @Override
    public List<ScmBackCategoryAttributeValueRelationEntity> listByBackCategoryIdSet(Set<String> backCategoryIdSet) {
        if (CollectionUtil.isEmpty(backCategoryIdSet)) {
            return List.of();
        }
        Wrapper<ScmBackCategoryAttributeValueRelationEntity> wrapper =
                new LambdaQueryWrapper<ScmBackCategoryAttributeValueRelationEntity>()
                        .in(ScmBackCategoryAttributeValueRelationEntity::getBackCategoryId, backCategoryIdSet);
        return relationMapper.selectList(wrapper);
    }

    @Override
    public List<ScmBackCategoryAttributeValueRelationEntity> listByAttributeIdAndBackCategoryIdSet(
            String attributeId, Set<String> backCategoryIdSet) {
        if (StrUtil.isBlank(attributeId) || CollectionUtil.isEmpty(backCategoryIdSet)) {
            return List.of();
        }
        Wrapper<ScmBackCategoryAttributeValueRelationEntity> wrapper =
                new LambdaQueryWrapper<ScmBackCategoryAttributeValueRelationEntity>()
                        .eq(ScmBackCategoryAttributeValueRelationEntity::getAttributeId, attributeId)
                        .in(ScmBackCategoryAttributeValueRelationEntity::getBackCategoryId, backCategoryIdSet);
        return relationMapper.selectList(wrapper);
    }

    @Override
    public long countByBackCategoryIdSet(Set<String> backCategoryIdSet) {
        if (CollectionUtil.isEmpty(backCategoryIdSet)) {
            return 0L;
        }
        Wrapper<ScmBackCategoryAttributeValueRelationEntity> wrapper =
                new LambdaQueryWrapper<ScmBackCategoryAttributeValueRelationEntity>()
                        .in(ScmBackCategoryAttributeValueRelationEntity::getBackCategoryId, backCategoryIdSet);
        return relationMapper.selectCount(wrapper);
    }

    @Override
    public long countByAttributeValueId(String attributeValueId) {
        if (StrUtil.isBlank(attributeValueId)) {
            return 0L;
        }
        Wrapper<ScmBackCategoryAttributeValueRelationEntity> wrapper =
                new LambdaQueryWrapper<ScmBackCategoryAttributeValueRelationEntity>()
                        .eq(ScmBackCategoryAttributeValueRelationEntity::getAttributeValueId, attributeValueId);
        return relationMapper.selectCount(wrapper);
    }

    @Override
    public long countByAttributeId(String attributeId) {
        if (StrUtil.isBlank(attributeId)) {
            return 0L;
        }
        Wrapper<ScmBackCategoryAttributeValueRelationEntity> wrapper =
                new LambdaQueryWrapper<ScmBackCategoryAttributeValueRelationEntity>()
                        .eq(ScmBackCategoryAttributeValueRelationEntity::getAttributeId, attributeId);
        return relationMapper.selectCount(wrapper);
    }

    @Override
    public List<ScmBackCategoryAttributeValueRelationEntity> listByAttributeValueIdSet(Set<String> attributeValueIdSet) {
        if (CollectionUtil.isEmpty(attributeValueIdSet)) {
            return List.of();
        }
        Wrapper<ScmBackCategoryAttributeValueRelationEntity> wrapper =
                new LambdaQueryWrapper<ScmBackCategoryAttributeValueRelationEntity>()
                        .in(ScmBackCategoryAttributeValueRelationEntity::getAttributeValueId, attributeValueIdSet)
                        .orderByDesc(ScmBackCategoryAttributeValueRelationEntity::getSort);
        return relationMapper.selectList(wrapper);
    }

    @Override
    public List<IdCountDto> countBackCategoryByAttributeValueIdSet(Collection<String> attributeValueIdSet) {
        if (CollectionUtil.isEmpty(attributeValueIdSet)) {
            return List.of();
        }
        return relationMapper.countBackCategoryByAttributeValueIdSet(attributeValueIdSet);
    }

}
