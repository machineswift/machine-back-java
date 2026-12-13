package com.machine.service.data.merchant.server;

import cn.hutool.json.JSONUtil;
import com.machine.client.data.merchant.IDataMerchantSettlementClient;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementCreateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementSetDefaultInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementUpdateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementUpdateStatusInputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantSettlementDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantSettlementListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.service.data.merchant.service.IDataMerchantSettlementService;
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
@RequestMapping("server/data/merchant/settlement")
public class DataMerchantSettlementServer implements IDataMerchantSettlementClient {

    @Autowired
    private IDataMerchantSettlementService settlementService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated DataMerchantSettlementCreateInputDto inputDto) {
        log.info("新增商家结算账户，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return settlementService.create(inputDto);
    }

    @Override
    @PostMapping("delete")
    public int delete(@RequestBody @Validated IdRequest request) {
        log.info("删除商家结算账户，request={}", JSONUtil.toJsonStr(request));
        return settlementService.delete(request);
    }

    @Override
    @PostMapping("update")
    public int update(@RequestBody @Validated DataMerchantSettlementUpdateInputDto inputDto) {
        log.info("修改商家结算账户，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return settlementService.update(inputDto);
    }

    @Override
    @PostMapping("set_default")
    public int setDefault(@RequestBody @Validated DataMerchantSettlementSetDefaultInputDto inputDto) {
        log.info("设置默认商家结算账户，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return settlementService.setDefault(inputDto);
    }

    @Override
    @PostMapping("update_status")
    public int updateStatus(@RequestBody @Validated DataMerchantSettlementUpdateStatusInputDto inputDto) {
        log.info("修改商家结算账户状态，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return settlementService.updateStatus(inputDto);
    }

    @Override
    @PostMapping("detail")
    public DataMerchantSettlementDetailOutputDto detail(@RequestBody @Validated IdRequest request) {
        return settlementService.detail(request);
    }

    @Override
    @PostMapping("list_by_merchant_id")
    public List<DataMerchantSettlementListOutputDto> listByMerchantId(@RequestBody @Validated IdRequest request) {
        return settlementService.listByMerchantId(request);
    }
}
