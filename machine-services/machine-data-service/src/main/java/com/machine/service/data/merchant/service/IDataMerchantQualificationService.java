package com.machine.service.data.merchant.service;

import com.machine.client.data.merchant.dto.input.DataMerchantQualificationCreateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantQualificationUpdateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantQualificationUpdateStatusInputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantQualificationDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantQualificationListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;

import java.util.List;

public interface IDataMerchantQualificationService {

    String create(DataMerchantQualificationCreateInputDto inputDto);

    int delete(IdRequest request);

    int update(DataMerchantQualificationUpdateInputDto inputDto);

    int updateStatus(DataMerchantQualificationUpdateStatusInputDto inputDto);

    DataMerchantQualificationDetailOutputDto detail(IdRequest request);

    List<DataMerchantQualificationListOutputDto> listByMerchantId(IdRequest request);
}
