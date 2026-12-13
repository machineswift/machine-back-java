package com.machine.service.data.merchant.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.data.merchant.dto.input.DataMerchantCreateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantPageInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantUpdateFileInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantUpdateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantUpdateStatusInputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;

import java.util.List;
import java.util.Map;

public interface IDataMerchantService {

    String create(DataMerchantCreateInputDto inputDto);

    int update(DataMerchantUpdateInputDto inputDto);

    int updateStatus(DataMerchantUpdateStatusInputDto inputDto);

    DataMerchantDetailOutputDto detail(IdRequest request);

    Page<DataMerchantListOutputDto> page(DataMerchantPageInputDto inputDto);

    int updateFileId(DataMerchantUpdateFileInputDto inputDto);

    Map<String, DataMerchantListOutputDto> mapByIdSet(IdSetRequest request);
}
