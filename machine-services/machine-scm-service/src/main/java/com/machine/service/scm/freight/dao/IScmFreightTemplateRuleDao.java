package com.machine.service.scm.freight.dao;

import com.machine.service.scm.freight.dao.mapper.entity.ScmFreightTemplateRuleEntity;

import java.util.List;

public interface IScmFreightTemplateRuleDao {

    String insert(ScmFreightTemplateRuleEntity entity);

    int deleteById(String id);

    int update(ScmFreightTemplateRuleEntity entity);

    ScmFreightTemplateRuleEntity getById(String id);

    List<ScmFreightTemplateRuleEntity> listByTemplateId(String templateId);

    int deleteByTemplateId(String templateId);
}
