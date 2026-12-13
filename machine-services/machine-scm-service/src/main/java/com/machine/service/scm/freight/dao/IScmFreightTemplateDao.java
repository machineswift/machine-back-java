package com.machine.service.scm.freight.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateQueryPageInputDto;
import com.machine.service.scm.freight.dao.mapper.entity.ScmFreightTemplateEntity;

import java.util.List;

public interface IScmFreightTemplateDao {

    String insert(ScmFreightTemplateEntity entity);

    int deleteById(String id);

    int update(ScmFreightTemplateEntity entity);

    ScmFreightTemplateEntity getById(String id);

    List<ScmFreightTemplateEntity> listByMerchantId(String merchantId);

    long countByMerchantIdAndName(String merchantId, String name);

    ScmFreightTemplateEntity getByMerchantIdAndName(String merchantId, String name);

    ScmFreightTemplateEntity getDefaultByMerchantId(String merchantId);

    int clearDefaultFlag(String merchantId);

    IPage<ScmFreightTemplateEntity> selectPage(ScmFreightTemplateQueryPageInputDto inputDto);
}
