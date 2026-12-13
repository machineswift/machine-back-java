package com.machine.app.admin.scm.freight.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.admin.scm.freight.business.IScmFreightTemplateBusiness;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateCreateRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateQueryListRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateQueryPageRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateSetDefaultRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateUpdateRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateUpdateStatusRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.response.ScmFreightTemplateDetailResponseVo;
import com.machine.app.admin.scm.freight.controller.vo.response.ScmFreightTemplateListResponseVo;
import com.machine.client.data.merchant.IDataMerchantClient;
import com.machine.client.data.merchant.dto.output.DataMerchantListOutputDto;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.client.scm.freight.IScmFreightTemplateClient;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateCreateInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateQueryListInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateQueryPageInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateSetDefaultInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateUpdateInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateUpdateStatusInputDto;
import com.machine.client.scm.freight.dto.output.ScmFreightTemplateDetailOutputDto;
import com.machine.client.scm.freight.dto.output.ScmFreightTemplateListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ScmFreightTemplateBusinessImpl implements IScmFreightTemplateBusiness {

    @Autowired
    private IScmFreightTemplateClient freightTemplateClient;

    @Autowired
    private IDataMerchantClient dataMerchantClient;

    @Autowired
    private IBIamUserClient biamUserClient;

    @Override
    public String create(ScmFreightTemplateCreateRequestVo request) {
        return freightTemplateClient.create(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmFreightTemplateCreateInputDto.class));
    }

    @Override
    public void deleteById(IdRequest request) {
        freightTemplateClient.deleteById(request);
    }

    @Override
    public void update(ScmFreightTemplateUpdateRequestVo request) {
        freightTemplateClient.update(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmFreightTemplateUpdateInputDto.class));
    }

    @Override
    public void updateStatus(ScmFreightTemplateUpdateStatusRequestVo request) {
        freightTemplateClient.updateStatus(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmFreightTemplateUpdateStatusInputDto.class));
    }

    @Override
    public void setDefault(ScmFreightTemplateSetDefaultRequestVo request) {
        freightTemplateClient.setDefault(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmFreightTemplateSetDefaultInputDto.class));
    }

    @Override
    public ScmFreightTemplateDetailResponseVo getById(IdRequest request) {
        ScmFreightTemplateDetailOutputDto outputDto = freightTemplateClient.getById(request);
        if (outputDto == null) {
            return null;
        }
        ScmFreightTemplateDetailResponseVo result =
                JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), ScmFreightTemplateDetailResponseVo.class);
        fillDetailNames(result);
        return result;
    }

    @Override
    public List<ScmFreightTemplateListResponseVo> listSimple(ScmFreightTemplateQueryListRequestVo request) {
        List<ScmFreightTemplateListOutputDto> list = freightTemplateClient.listSimple(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmFreightTemplateQueryListInputDto.class));
        if (CollectionUtil.isEmpty(list)) {
            return List.of();
        }
        List<ScmFreightTemplateListResponseVo> result = list.stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmFreightTemplateListResponseVo.class))
                .collect(Collectors.toList());
        fillListNames(result);
        return result;
    }

    @Override
    public PageResponse<ScmFreightTemplateListResponseVo> pageExpand(ScmFreightTemplateQueryPageRequestVo request) {
        PageResponse<ScmFreightTemplateListOutputDto> page = freightTemplateClient.selectPage(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmFreightTemplateQueryPageInputDto.class));
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<ScmFreightTemplateListResponseVo> records = page.getRecords().stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmFreightTemplateListResponseVo.class))
                .collect(Collectors.toList());
        fillListNames(records);
        PageResponse<ScmFreightTemplateListResponseVo> result =
                new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
        result.setSearchAfterToken(page.getSearchAfterToken());
        return result;
    }

    private void fillListNames(List<ScmFreightTemplateListResponseVo> list) {
        if (CollectionUtil.isEmpty(list)) {
            return;
        }
        Set<String> merchantIdSet = new HashSet<>();
        Set<String> userIdSet = new HashSet<>();
        for (ScmFreightTemplateListResponseVo item : list) {
            if (StrUtil.isNotBlank(item.getMerchantId())) {
                merchantIdSet.add(item.getMerchantId());
            }
            if (StrUtil.isNotBlank(item.getCreateBy())) {
                userIdSet.add(item.getCreateBy());
            }
            if (StrUtil.isNotBlank(item.getUpdateBy())) {
                userIdSet.add(item.getUpdateBy());
            }
        }
        Map<String, DataMerchantListOutputDto> merchantMap = loadMerchantMap(merchantIdSet);
        Map<String, BIamUserDetailOutputDto> userMap = loadUserMap(userIdSet);
        for (ScmFreightTemplateListResponseVo item : list) {
            DataMerchantListOutputDto merchant = merchantMap.get(item.getMerchantId());
            if (null != merchant) {
                item.setMerchantName(merchant.getName());
            }
            BIamUserDetailOutputDto createUser = userMap.get(item.getCreateBy());
            if (null != createUser) {
                item.setCreateName(createUser.getName());
            }
            BIamUserDetailOutputDto updateUser = userMap.get(item.getUpdateBy());
            if (null != updateUser) {
                item.setUpdateName(updateUser.getName());
            }
        }
    }

    private void fillDetailNames(ScmFreightTemplateDetailResponseVo detail) {
        if (null == detail) {
            return;
        }
        Set<String> merchantIdSet = new HashSet<>();
        if (StrUtil.isNotBlank(detail.getMerchantId())) {
            merchantIdSet.add(detail.getMerchantId());
        }
        Set<String> userIdSet = new HashSet<>();
        if (StrUtil.isNotBlank(detail.getCreateBy())) {
            userIdSet.add(detail.getCreateBy());
        }
        if (StrUtil.isNotBlank(detail.getUpdateBy())) {
            userIdSet.add(detail.getUpdateBy());
        }
        DataMerchantListOutputDto merchant = loadMerchantMap(merchantIdSet).get(detail.getMerchantId());
        if (null != merchant) {
            detail.setMerchantName(merchant.getName());
        }
        Map<String, BIamUserDetailOutputDto> userMap = loadUserMap(userIdSet);
        BIamUserDetailOutputDto createUser = userMap.get(detail.getCreateBy());
        if (null != createUser) {
            detail.setCreateName(createUser.getName());
        }
        BIamUserDetailOutputDto updateUser = userMap.get(detail.getUpdateBy());
        if (null != updateUser) {
            detail.setUpdateName(updateUser.getName());
        }
    }

    private Map<String, DataMerchantListOutputDto> loadMerchantMap(Set<String> merchantIdSet) {
        if (CollectionUtil.isEmpty(merchantIdSet)) {
            return Map.of();
        }
        Map<String, DataMerchantListOutputDto> result =
                dataMerchantClient.mapByIdSet(new IdSetRequest(new HashSet<>(merchantIdSet)));
        return null == result ? Map.of() : result;
    }

    private Map<String, BIamUserDetailOutputDto> loadUserMap(Set<String> userIdSet) {
        if (CollectionUtil.isEmpty(userIdSet)) {
            return Map.of();
        }
        Map<String, BIamUserDetailOutputDto> result = biamUserClient.mapByIdSet(new IdSetRequest(userIdSet));
        return null == result ? Map.of() : result;
    }
}
