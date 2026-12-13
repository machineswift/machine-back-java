package com.machine.service.scm.freight.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.service.scm.freight.dao.IScmFreightTemplateRuleAreaDao;
import com.machine.service.scm.freight.dao.mapper.ScmFreightTemplateRuleAreaMapper;
import com.machine.service.scm.freight.dao.mapper.entity.ScmFreightTemplateRuleAreaEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ScmFreightTemplateRuleAreaDaoImpl implements IScmFreightTemplateRuleAreaDao {

    @Autowired
    private ScmFreightTemplateRuleAreaMapper freightTemplateRuleAreaMapper;

    @Override
    public String insert(ScmFreightTemplateRuleAreaEntity entity) {
        freightTemplateRuleAreaMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return freightTemplateRuleAreaMapper.deleteById(id);
    }

    @Override
    public int update(ScmFreightTemplateRuleAreaEntity entity) {
        return freightTemplateRuleAreaMapper.updateById(entity);
    }

    @Override
    public ScmFreightTemplateRuleAreaEntity getById(String id) {
        return freightTemplateRuleAreaMapper.selectById(id);
    }

    @Override
    public List<ScmFreightTemplateRuleAreaEntity> listByRuleId(String ruleId) {
        if (StrUtil.isBlank(ruleId)) {
            return List.of();
        }
        return freightTemplateRuleAreaMapper.selectList(new LambdaQueryWrapper<ScmFreightTemplateRuleAreaEntity>()
                .eq(ScmFreightTemplateRuleAreaEntity::getRuleId, ruleId)
        );
    }

    @Override
    public int deleteByRuleId(String ruleId) {
        if (StrUtil.isBlank(ruleId)) {
            return 0;
        }
        return freightTemplateRuleAreaMapper.delete(new LambdaQueryWrapper<ScmFreightTemplateRuleAreaEntity>()
                .eq(ScmFreightTemplateRuleAreaEntity::getRuleId, ruleId)
        );
    }
}
