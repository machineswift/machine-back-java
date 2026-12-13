package com.machine.client.data.merchant;

import com.machine.client.data.merchant.dto.input.*;
import com.machine.client.data.merchant.dto.output.DataMerchantDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantListOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@FeignClient(name = "machine-data-service", path = "machine-data-service/server/data/merchant",
        configuration = OpenFeignMinTimeConfig.class)
public interface IDataMerchantClient {

    @PostMapping("create")
    String create(@RequestBody @Validated DataMerchantCreateInputDto inputDto);

    @PostMapping("update")
    int update(@RequestBody @Validated DataMerchantUpdateInputDto inputDto);

    @PostMapping("update_status")
    int updateStatus(@RequestBody @Validated DataMerchantUpdateStatusInputDto inputDto);

    @PostMapping("detail")
    DataMerchantDetailOutputDto detail(@RequestBody @Validated IdRequest request);

    @PostMapping("update_file_id")
    int updateFileId(@RequestBody @Valid DataMerchantUpdateFileInputDto inputDto);

    @PostMapping("map_by_id_set")
    Map<String, DataMerchantListOutputDto> mapByIdSet(@RequestBody @Valid IdSetRequest request);

    @PostMapping("select_page")
    PageResponse<DataMerchantListOutputDto> selectPage(@RequestBody @Validated DataMerchantPageInputDto inputDto);

}
