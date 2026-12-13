package com.machine.app.admin.data.merchant.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.admin.data.merchant.business.IDataMerchantSettlementBusiness;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantSettlementCreateRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantSettlementSetDefaultRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantSettlementUpdateRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantSettlementUpdateStatusRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantSettlementDetailResponseVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantSettlementListResponseVo;
import com.machine.client.data.merchant.IDataMerchantSettlementClient;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementCreateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementSetDefaultInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementUpdateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementUpdateStatusInputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantSettlementDetailOutputDto;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
public class DataMerchantSettlementBusinessImpl implements IDataMerchantSettlementBusiness {

    @Autowired
    private IDataMerchantSettlementClient settlementClient;

    @Autowired
    private IBIamUserClient userClient;

    @Override
    public String create(DataMerchantSettlementCreateRequestVo request) {
        DataMerchantSettlementCreateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), DataMerchantSettlementCreateInputDto.class);
        return settlementClient.create(inputDto);
    }

    @Override
    public void delete(IdRequest request) {
        settlementClient.delete(request);
    }

    @Override
    public void update(DataMerchantSettlementUpdateRequestVo request) {
        DataMerchantSettlementUpdateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), DataMerchantSettlementUpdateInputDto.class);
        settlementClient.update(inputDto);
    }

    @Override
    public void setDefault(DataMerchantSettlementSetDefaultRequestVo request) {
        DataMerchantSettlementSetDefaultInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), DataMerchantSettlementSetDefaultInputDto.class);
        settlementClient.setDefault(inputDto);
    }

    @Override
    public void updateStatus(DataMerchantSettlementUpdateStatusRequestVo request) {
        DataMerchantSettlementUpdateStatusInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), DataMerchantSettlementUpdateStatusInputDto.class);
        settlementClient.updateStatus(inputDto);
    }

    @Override
    public DataMerchantSettlementDetailResponseVo detail(IdRequest request) {
        DataMerchantSettlementDetailOutputDto outputDto = settlementClient.detail(request);
        if (outputDto == null) {
            return null;
        }

        DataMerchantSettlementDetailResponseVo responseVo =
                JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), DataMerchantSettlementDetailResponseVo.class);

        // 填充创建人/操作人姓名
        Set<String> userIdSet = new HashSet<>();
        if (StrUtil.isNotBlank(responseVo.getCreateBy())) {
            userIdSet.add(responseVo.getCreateBy());
        }
        if (StrUtil.isNotBlank(responseVo.getUpdateBy())) {
            userIdSet.add(responseVo.getUpdateBy());
        }
        if (CollectionUtil.isNotEmpty(userIdSet)) {
            Map<String, BIamUserDetailOutputDto> userMap = userClient.mapByIdSet(new IdSetRequest(userIdSet));
            if (userMap.containsKey(responseVo.getCreateBy())) {
                responseVo.setCreateName(userMap.get(responseVo.getCreateBy()).getName());
            }
            if (userMap.containsKey(responseVo.getUpdateBy())) {
                responseVo.setUpdateName(userMap.get(responseVo.getUpdateBy()).getName());
            }
        }

        return responseVo;
    }

    @Override
    public List<DataMerchantSettlementListResponseVo> listByMerchantId(IdRequest request) {
        List<DataMerchantSettlementListResponseVo> list = JSONUtil.toList(
                JSONUtil.toJsonStr(settlementClient.listByMerchantId(request)),
                DataMerchantSettlementListResponseVo.class);
        if (CollectionUtil.isEmpty(list)) {
            return List.of();
        }
        return list;
    }

}
