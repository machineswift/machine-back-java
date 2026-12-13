package com.machine.service.data.merchant.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.data.merchant.dto.input.DataMerchantPageInputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.service.data.merchant.dao.mapper.entity.DataMerchantEntity;

import java.util.Collection;
import java.util.List;

public interface IDataMerchantDao {

    String insert(DataMerchantEntity entity);

    int update(DataMerchantEntity entity);

    int updateStatus(String id,
                     StatusEnum status);

    int updateAuditStatus(String id,
                          PceAuditStatusEnum auditStatus);

    DataMerchantEntity getById(String id);

    DataMerchantEntity getByCode(String code);

    DataMerchantEntity getByLicenseNo(String licenseNo);

    List<DataMerchantEntity> selectByIds(Collection<String> ids);

    List<DataMerchantEntity> listByStatus(StatusEnum status);

    Page<DataMerchantEntity> selectPage(DataMerchantPageInputDto inputDto);

    List<DataMerchantEntity> listByIdSet(Collection<String> idSet);

}
