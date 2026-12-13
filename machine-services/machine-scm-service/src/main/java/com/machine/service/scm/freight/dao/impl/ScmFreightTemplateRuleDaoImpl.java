package com.machine.service.scm.freight.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.service.scm.freight.dao.IScmFreightTemplateRuleDao;
import com.machine.service.scm.freight.dao.mapper.ScmFreightTemplateRuleMapper;
import com.machine.service.scm.freight.dao.mapper.entity.ScmFreightTemplateRuleEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ScmFreightTemplateRuleDaoImpl implements IScmFreightTemplateRuleDao {

    @Autowired
    private ScmFreightTemplateRuleMapper freightTemplateRuleMapper;

    @Override
    public String insert(ScmFreightTemplateRuleEntity entity) {
        freightTemplateRuleMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int deleteById(String id) {
        return freightTemplateRuleMapper.deleteById(id);
    }

    @Override
    public int update(ScmFreightTemplateRuleEntity entity) {
        return freightTemplateRuleMapper.updateById(entity);
    }

    @Override
    public ScmFreightTemplateRuleEntity getById(String id) {
        return freightTemplateRuleMapper.selectById(id);
    }

    @Override
    public List<ScmFreightTemplateRuleEntity> listByTemplateId(String templateId) {
        if (StrUtil.isBlank(templateId)) {
            return List.of();
        }
        return freightTemplateRuleMapper.selectList(new LambdaQueryWrapper<ScmFreightTemplateRuleEntity>()
                .eq(ScmFreightTemplateRuleEntity::getTemplateId, templateId)
                .orderByDesc(ScmFreightTemplateRuleEntity::getSort)
        );
    }

    @Override
    public int deleteByTemplateId(String templateId) {
        if (StrUtil.isBlank(templateId)) {
            return 0;
        }
        return freightTemplateRuleMapper.delete(new LambdaQueryWrapper<ScmFreightTemplateRuleEntity>()
                .eq(ScmFreightTemplateRuleEntity::getTemplateId, templateId)
        );
    }
}
