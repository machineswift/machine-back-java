package com.machine.client.data.merchant;

import com.machine.client.data.merchant.dto.input.DataMerchantQualificationCreateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantQualificationUpdateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantQualificationUpdateStatusInputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantQualificationDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantQualificationListOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "machine-data-service", path = "machine-data-service/server/data/merchant/qualification",
        configuration = OpenFeignMinTimeConfig.class)
public interface IDataMerchantQualificationClient {

    @PostMapping("create")
    String create(@RequestBody @Validated DataMerchantQualificationCreateInputDto inputDto);

    @PostMapping("delete")
    int delete(@RequestBody @Validated IdRequest request);

    @PostMapping("update")
    int update(@RequestBody @Validated DataMerchantQualificationUpdateInputDto inputDto);

    @PostMapping("detail")
    DataMerchantQualificationDetailOutputDto detail(@RequestBody @Validated IdRequest request);

    @PostMapping("update_status")
    int updateStatus(@RequestBody @Validated DataMerchantQualificationUpdateStatusInputDto inputDto);

    @PostMapping("list_by_merchant_id")
    List<DataMerchantQualificationListOutputDto> listByMerchantId(@RequestBody @Validated IdRequest request);

}
