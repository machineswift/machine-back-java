package com.machine.service.data.merchant.dao;

import com.machine.service.data.merchant.dao.mapper.entity.DataMerchantSettlementEntity;

import java.util.List;

public interface IDataMerchantSettlementDao {

    String insert(DataMerchantSettlementEntity entity);

    int update(DataMerchantSettlementEntity entity);

    int deleteById(String id);

    DataMerchantSettlementEntity getById(String id);

    List<DataMerchantSettlementEntity> listByMerchantId(String merchantId);

    DataMerchantSettlementEntity getDefaultByMerchantId(String merchantId);

    DataMerchantSettlementEntity getByMerchantIdAndAccountNo(String merchantId,
                                                             String accountNo);

    int clearDefaultFlag(String merchantId);
}
