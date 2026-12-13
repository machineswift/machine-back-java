package com.machine.service.data.merchant.server;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.data.merchant.IDataMerchantClient;
import com.machine.client.data.merchant.dto.input.DataMerchantCreateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantPageInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantUpdateFileInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantUpdateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantUpdateStatusInputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.data.merchant.service.IDataMerchantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;


@Slf4j
@RestController
@RequestMapping("server/data/merchant")
public class DataMerchantServer implements IDataMerchantClient {

    @Autowired
    private IDataMerchantService merchantService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated DataMerchantCreateInputDto inputDto) {
        log.info("创建商家，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return merchantService.create(inputDto);
    }

    @Override
    @PostMapping("update")
    public int update(@RequestBody @Validated DataMerchantUpdateInputDto inputDto) {
        log.info("修改商家，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return merchantService.update(inputDto);
    }

    @Override
    @PostMapping("update_status")
    public int updateStatus(@RequestBody @Validated DataMerchantUpdateStatusInputDto inputDto) {
        log.info("修改商家平台状态，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return merchantService.updateStatus(inputDto);
    }

    @Override
    @PostMapping("detail")
    public DataMerchantDetailOutputDto detail(@RequestBody @Validated IdRequest request) {
        return merchantService.detail(request);
    }

    @Override
    @PostMapping("update_file_id")
    public int updateFileId(@RequestBody @Validated DataMerchantUpdateFileInputDto inputDto) {
        return merchantService.updateFileId(inputDto);
    }

    @Override
    @PostMapping("map_by_id_set")
    public Map<String, DataMerchantListOutputDto> mapByIdSet(@RequestBody @Validated IdSetRequest request) {
        return merchantService.mapByIdSet(request);
    }

    @Override
    @PostMapping("select_page")
    public PageResponse<DataMerchantListOutputDto> selectPage(@RequestBody @Validated DataMerchantPageInputDto inputDto) {
        Page<DataMerchantListOutputDto> pageResult = merchantService.page(inputDto);
        return new PageResponse<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal(), pageResult.getRecords());
    }
}
