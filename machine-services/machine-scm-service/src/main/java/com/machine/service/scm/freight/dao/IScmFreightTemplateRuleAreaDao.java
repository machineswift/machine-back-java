package com.machine.service.scm.freight.dao;

import com.machine.service.scm.freight.dao.mapper.entity.ScmFreightTemplateRuleAreaEntity;

import java.util.List;

public interface IScmFreightTemplateRuleAreaDao {

    String insert(ScmFreightTemplateRuleAreaEntity entity);

    int deleteById(String id);

    int update(ScmFreightTemplateRuleAreaEntity entity);

    ScmFreightTemplateRuleAreaEntity getById(String id);

    List<ScmFreightTemplateRuleAreaEntity> listByRuleId(String ruleId);

    int deleteByRuleId(String ruleId);
}
