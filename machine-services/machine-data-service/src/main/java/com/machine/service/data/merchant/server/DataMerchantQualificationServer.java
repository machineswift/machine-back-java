package com.machine.service.data.merchant.server;

import cn.hutool.json.JSONUtil;
import com.machine.client.data.merchant.IDataMerchantQualificationClient;
import com.machine.client.data.merchant.dto.input.DataMerchantQualificationCreateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantQualificationUpdateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantQualificationUpdateStatusInputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantQualificationDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantQualificationListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.service.data.merchant.service.IDataMerchantQualificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("server/data/merchant/qualification")
public class DataMerchantQualificationServer implements IDataMerchantQualificationClient {

    @Autowired
    private IDataMerchantQualificationService qualificationService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated DataMerchantQualificationCreateInputDto inputDto) {
        log.info("新增商家资质，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return qualificationService.create(inputDto);
    }

    @Override
    @PostMapping("delete")
    public int delete(@RequestBody @Validated IdRequest request) {
        log.info("删除商家资质，request={}", JSONUtil.toJsonStr(request));
        return qualificationService.delete(request);
    }

    @Override
    @PostMapping("update")
    public int update(@RequestBody @Validated DataMerchantQualificationUpdateInputDto inputDto) {
        log.info("修改商家资质，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return qualificationService.update(inputDto);
    }

    @Override
    @PostMapping("update_status")
    public int updateStatus(@RequestBody @Validated DataMerchantQualificationUpdateStatusInputDto inputDto) {
        log.info("修改商家资质状态，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return qualificationService.updateStatus(inputDto);
    }

    @Override
    @PostMapping("detail")
    public DataMerchantQualificationDetailOutputDto detail(@RequestBody @Validated IdRequest request) {
        return qualificationService.detail(request);
    }

    @Override
    @PostMapping("list_by_merchant_id")
    public List<DataMerchantQualificationListOutputDto> listByMerchantId(@RequestBody @Validated IdRequest request) {
        return qualificationService.listByMerchantId(request);
    }
}
