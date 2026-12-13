package com.machine.service.data.merchant.dao;

import com.machine.sdk.base.envm.data.merchant.DataMerchantQualificationTypeEnum;
import com.machine.service.data.merchant.dao.mapper.entity.DataMerchantQualificationEntity;

import java.util.List;

public interface IDataMerchantQualificationDao {

    String insert(DataMerchantQualificationEntity entity);

    int update(DataMerchantQualificationEntity entity);

    int deleteById(String id);

    DataMerchantQualificationEntity getById(String id);

    List<DataMerchantQualificationEntity> listByMerchantId(String merchantId);

    List<DataMerchantQualificationEntity> listByMerchantIdAndType(String merchantId,
                                                                  DataMerchantQualificationTypeEnum type);

    DataMerchantQualificationEntity getByMerchantIdAndTypeAndCertificateNo(String merchantId,
                                                                           DataMerchantQualificationTypeEnum type,
                                                                           String certificateNo);
}
