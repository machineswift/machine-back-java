package com.machine.service.data.merchant.service;

import com.machine.client.data.merchant.dto.input.DataMerchantSettlementCreateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementSetDefaultInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementUpdateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementUpdateStatusInputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantSettlementDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantSettlementListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;

import java.util.List;

public interface IDataMerchantSettlementService {

    String create(DataMerchantSettlementCreateInputDto inputDto);

    int delete(IdRequest request);

    int update(DataMerchantSettlementUpdateInputDto inputDto);

    int setDefault(DataMerchantSettlementSetDefaultInputDto inputDto);

    int updateStatus(DataMerchantSettlementUpdateStatusInputDto inputDto);

    DataMerchantSettlementDetailOutputDto detail(IdRequest request);

    List<DataMerchantSettlementListOutputDto> listByMerchantId(IdRequest request);
}
