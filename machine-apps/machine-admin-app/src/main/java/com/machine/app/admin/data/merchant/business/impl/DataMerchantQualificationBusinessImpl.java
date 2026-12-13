package com.machine.app.admin.data.merchant.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.admin.data.merchant.business.IDataMerchantQualificationBusiness;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantQualificationCreateRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantQualificationUpdateRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantQualificationUpdateStatusRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantQualificationDetailResponseVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantQualificationListResponseVo;
import com.machine.client.data.merchant.IDataMerchantQualificationClient;
import com.machine.client.data.merchant.dto.input.DataMerchantQualificationCreateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantQualificationUpdateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantQualificationUpdateStatusInputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantQualificationDetailOutputDto;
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
public class DataMerchantQualificationBusinessImpl implements IDataMerchantQualificationBusiness {

    @Autowired
    private IDataMerchantQualificationClient qualificationClient;

    @Autowired
    private IBIamUserClient userClient;

    @Override
    public String create(DataMerchantQualificationCreateRequestVo request) {
        DataMerchantQualificationCreateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), DataMerchantQualificationCreateInputDto.class);
        return qualificationClient.create(inputDto);
    }

    @Override
    public void delete(IdRequest request) {
        qualificationClient.delete(request);
    }

    @Override
    public void update(DataMerchantQualificationUpdateRequestVo request) {
        DataMerchantQualificationUpdateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), DataMerchantQualificationUpdateInputDto.class);
        qualificationClient.update(inputDto);
    }

    @Override
    public void updateStatus(DataMerchantQualificationUpdateStatusRequestVo request) {
        DataMerchantQualificationUpdateStatusInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), DataMerchantQualificationUpdateStatusInputDto.class);
        qualificationClient.updateStatus(inputDto);
    }

    @Override
    public DataMerchantQualificationDetailResponseVo detail(IdRequest request) {
        DataMerchantQualificationDetailOutputDto outputDto = qualificationClient.detail(request);
        if (outputDto == null) {
            return null;
        }

        DataMerchantQualificationDetailResponseVo responseVo =
                JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), DataMerchantQualificationDetailResponseVo.class);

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
    public List<DataMerchantQualificationListResponseVo> listByMerchantId(IdRequest request) {
        List<DataMerchantQualificationListResponseVo> list = JSONUtil.toList(
                JSONUtil.toJsonStr(qualificationClient.listByMerchantId(request)),
                DataMerchantQualificationListResponseVo.class);
        if (CollectionUtil.isEmpty(list)) {
            return List.of();
        }
        return list;
    }

}
