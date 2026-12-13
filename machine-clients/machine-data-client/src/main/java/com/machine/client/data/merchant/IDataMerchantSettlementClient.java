package com.machine.client.data.merchant;

import com.machine.client.data.merchant.dto.input.DataMerchantSettlementCreateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementSetDefaultInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementUpdateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementUpdateStatusInputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantSettlementDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantSettlementListOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "machine-data-service", path = "machine-data-service/server/data/merchant/settlement",
        configuration = OpenFeignMinTimeConfig.class)
public interface IDataMerchantSettlementClient {

    @PostMapping("create")
    String create(@RequestBody @Validated DataMerchantSettlementCreateInputDto inputDto);

    @PostMapping("delete")
    int delete(@RequestBody @Validated IdRequest request);

    @PostMapping("update")
    int update(@RequestBody @Validated DataMerchantSettlementUpdateInputDto inputDto);

    @PostMapping("set_default")
    int setDefault(@RequestBody @Validated DataMerchantSettlementSetDefaultInputDto inputDto);

    @PostMapping("detail")
    DataMerchantSettlementDetailOutputDto detail(@RequestBody @Validated IdRequest request);

    @PostMapping("update_status")
    int updateStatus(@RequestBody @Validated DataMerchantSettlementUpdateStatusInputDto inputDto);

    @PostMapping("list_by_merchant_id")
    List<DataMerchantSettlementListOutputDto> listByMerchantId(@RequestBody @Validated IdRequest request);

}
