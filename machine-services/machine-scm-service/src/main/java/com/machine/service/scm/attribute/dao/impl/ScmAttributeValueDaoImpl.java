package com.machine.service.scm.attribute.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueQueryInputDto;
import com.machine.service.scm.attribute.dao.IScmAttributeValueDao;
import com.machine.service.scm.attribute.dao.mapper.ScmAttributeValueMapper;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmAttributeValueEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Repository
public class ScmAttributeValueDaoImpl implements IScmAttributeValueDao {

    @Autowired
    private ScmAttributeValueMapper attributeValueMapper;

    @Override
    public String insert(ScmAttributeValueEntity entity) {
        attributeValueMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return attributeValueMapper.deleteById(id);
    }

    @Override
    public int update(ScmAttributeValueEntity entity) {
        return attributeValueMapper.updateById(entity);
    }

    @Override
    public int countByAttributeIdAndCode(String attributeId, String code) {
        return attributeValueMapper.countByAttributeIdAndCode(attributeId, code);
    }

    @Override
    public int countByAttributeId(String attributeId) {
        if (StrUtil.isBlank(attributeId)) {
            return 0;
        }
        Wrapper<ScmAttributeValueEntity> wrapper = new LambdaQueryWrapper<ScmAttributeValueEntity>()
                .eq(ScmAttributeValueEntity::getAttributeId, attributeId);
        return attributeValueMapper.selectCount(wrapper).intValue();
    }

    @Override
    public int countByAttributeIdAndName(String attributeId, String name) {
        return attributeValueMapper.countByAttributeIdAndName(attributeId, name);
    }

    @Override
    public ScmAttributeValueEntity getByAttributeIdAndCode(String attributeId, String code) {
        return attributeValueMapper.getByAttributeIdAndCode(attributeId, code);
    }

    @Override
    public ScmAttributeValueEntity getByAttributeIdAndName(String attributeId, String name) {
        return attributeValueMapper.getByAttributeIdAndName(attributeId, name);
    }

    @Override
    public ScmAttributeValueEntity getById(String id) {
        return attributeValueMapper.selectById(id);
    }

    @Override
    public List<ScmAttributeValueEntity> listByIdSet(Collection<String> idSet) {
        if (CollectionUtil.isEmpty(idSet)) {
            return List.of();
        }
        return attributeValueMapper.selectByIds(idSet);
    }

    @Override
    public List<ScmAttributeValueEntity> listByAttributeId(String attributeId) {
        return attributeValueMapper.listByAttributeId(attributeId);
    }

    @Override
    public List<ScmAttributeValueEntity> listByCondition(ScmAttributeValueQueryInputDto inputDto,
                                                         Set<String> backCategoryIdIn) {
        return attributeValueMapper.listByCondition(inputDto, backCategoryIdIn);
    }

}