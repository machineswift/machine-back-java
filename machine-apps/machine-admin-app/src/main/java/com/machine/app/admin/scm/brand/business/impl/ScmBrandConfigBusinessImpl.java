package com.machine.app.admin.scm.brand.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.admin.scm.brand.business.IScmBrandConfigBusiness;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigCreateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigQueryPageRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigUpdateBackCategoryRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigUpdateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigUpdateStatusRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmBrandConfigDetailResponseVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmBrandConfigListResponseVo;
import com.machine.client.data.brand.IDataBrandClient;
import com.machine.client.data.brand.dto.output.DataBrandDetailOutputDto;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.client.scm.brand.IScmBackCategoryBrandRelationClient;
import com.machine.client.scm.brand.IScmBrandConfigClient;
import com.machine.client.scm.brand.dto.ScmBrandConfigBackCategoryItemDto;
import com.machine.client.scm.category.dto.output.ScmBackCategoryTreeSimpleOutputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigCreateInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigQueryPageInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateBackCategoryInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateStatusInputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigBackCategoryRelationOutputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigDetailOutputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.sdk.base.tool.TreeUtil;
import com.machine.starter.redis.cache.scm.RedisScmBackCategoryCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ScmBrandConfigBusinessImpl implements IScmBrandConfigBusiness {

    @Autowired
    private IScmBrandConfigClient brandConfigClient;

    @Autowired
    private IScmBackCategoryBrandRelationClient backCategoryBrandRelationClient;

    @Autowired
    private IDataBrandClient dataBrandClient;

    @Autowired
    private RedisScmBackCategoryCache cacheScmBackCategory;

    @Autowired
    private IBIamUserClient userClient;

    @Override
    public String create(ScmBrandConfigCreateRequestVo request) {
        ScmBrandConfigCreateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmBrandConfigCreateInputDto.class);
        return brandConfigClient.create(inputDto);
    }

    @Override
    public void deleteById(IdRequest request) {
        brandConfigClient.deleteById(request);
    }

    @Override
    public void update(ScmBrandConfigUpdateRequestVo request) {
        brandConfigClient.update(JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmBrandConfigUpdateInputDto.class));
    }

    @Override
    public void updateStatus(ScmBrandConfigUpdateStatusRequestVo request) {
        brandConfigClient.updateStatus(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmBrandConfigUpdateStatusInputDto.class));
    }

    @Override
    public void updateBackCategory(ScmBrandConfigUpdateBackCategoryRequestVo request) {
        ScmBrandConfigUpdateBackCategoryInputDto inputDto = new ScmBrandConfigUpdateBackCategoryInputDto();
        inputDto.setBrandId(request.getBrandId());
        inputDto.setBackCategoryItemList(JSONUtil.toList(
                JSONUtil.toJsonStr(request.getBackCategoryItemList()), ScmBrandConfigBackCategoryItemDto.class));
        brandConfigClient.updateBackCategory(inputDto);
    }

    @Override
    public ScmBrandConfigDetailResponseVo getById(IdRequest request) {
        ScmBrandConfigDetailOutputDto outputDto = brandConfigClient.getById(request);
        if (outputDto == null) {
            return null;
        }
        ScmBrandConfigDetailResponseVo responseVo =
                JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), ScmBrandConfigDetailResponseVo.class);
        DataBrandDetailOutputDto brand = dataBrandClient.detail(new IdRequest(outputDto.getBrandId()));
        if (brand != null) {
            fillBrand(responseVo, brand);
        }
        List<ScmBrandConfigBackCategoryRelationOutputDto> relations =
                backCategoryBrandRelationClient.listByBrandId(new IdRequest(outputDto.getBrandId()));
        List<ScmBrandConfigDetailResponseVo.BackCategoryBrandRelationItem> relationItems =
                CollectionUtil.isEmpty(relations) ? List.of() : relations.stream()
                        .map(relation -> JSONUtil.toBean(JSONUtil.toJsonStr(relation),
                                ScmBrandConfigDetailResponseVo.BackCategoryBrandRelationItem.class))
                        .collect(Collectors.toList());

        fillBackCategoryInfo(relationItems);
        responseVo.setBackCategoryItemList(relationItems);
        fillUserNames(List.of(responseVo));
        return responseVo;
    }

    @Override
    public PageResponse<ScmBrandConfigListResponseVo> pageExpand(ScmBrandConfigQueryPageRequestVo request) {
        ScmBrandConfigQueryPageInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmBrandConfigQueryPageInputDto.class);
        PageResponse<ScmBrandConfigListOutputDto> page = brandConfigClient.selectPage(inputDto);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }

        List<ScmBrandConfigListResponseVo> records = page.getRecords().stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmBrandConfigListResponseVo.class))
                .collect(Collectors.toList());
        Set<String> brandIdSet = records.stream().map(ScmBrandConfigListResponseVo::getBrandId)
                .collect(Collectors.toSet());
        Map<String, DataBrandDetailOutputDto> brandMap = dataBrandClient.mapByIdSet(new IdSetRequest(brandIdSet));
        if (brandMap != null) {
            for (ScmBrandConfigListResponseVo record : records) {
                DataBrandDetailOutputDto brand = brandMap.get(record.getBrandId());
                if (brand != null) {
                    fillBrand(record, brand);
                }
            }
        }
        fillBackCategoryNumber(records);
        fillUserNames(records);
        return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    private void fillBackCategoryNumber(List<ScmBrandConfigListResponseVo> records) {
        Set<String> brandIdSet = records.stream()
                .map(ScmBrandConfigListResponseVo::getBrandId)
                .collect(Collectors.toSet());
        Map<String, Integer> countMap =
                backCategoryBrandRelationClient.mapBackCategoryCountByBrandIdSet(new IdSetRequest(brandIdSet));
        if (countMap == null) {
            countMap = Map.of();
        }
        for (ScmBrandConfigListResponseVo record : records) {
            record.setBackCategoryNumber(countMap.getOrDefault(record.getBrandId(), 0));
        }
    }

    /** 填充关联后台分类的编码与全称（用「-」连接父级名称） */
    private void fillBackCategoryInfo(List<ScmBrandConfigDetailResponseVo.BackCategoryBrandRelationItem> itemList) {
        if (CollectionUtil.isEmpty(itemList)) {
            return;
        }
        Set<String> backCategoryIdSet = new HashSet<>();
        for (ScmBrandConfigDetailResponseVo.BackCategoryBrandRelationItem item : itemList) {
            if (StrUtil.isNotBlank(item.getBackCategoryId())) {
                backCategoryIdSet.add(item.getBackCategoryId());
            }
        }
        if (CollectionUtil.isEmpty(backCategoryIdSet)) {
            return;
        }

        ScmBackCategoryTreeSimpleOutputDto tree = cacheScmBackCategory.treeSimple();
        if (null == tree) {
            return;
        }

        Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> nodeListMap =
                TreeUtil.getParentNodeListMap(tree, backCategoryIdSet);
        for (ScmBrandConfigDetailResponseVo.BackCategoryBrandRelationItem item : itemList) {
            List<ScmBackCategoryTreeSimpleOutputDto> nodeList = nodeListMap.get(item.getBackCategoryId());
            if (CollectionUtil.isNotEmpty(nodeList)) {
                nodeList = nodeList.subList(1, nodeList.size());
            }
            
            item.setBackCategoryFullName(joinBackCategoryName(nodeList));
            item.setBackCategoryCode(CollectionUtil.isEmpty(nodeList) ? null : nodeList.getLast().getCode());
        }
    }

    private String joinBackCategoryName(List<ScmBackCategoryTreeSimpleOutputDto> nodeList) {
        if (CollectionUtil.isEmpty(nodeList)) {
            return null;
        }
        return nodeList.stream()
                .map(ScmBackCategoryTreeSimpleOutputDto::getName)
                .collect(Collectors.joining("-"));
    }

    private void fillBrand(ScmBrandConfigDetailResponseVo response, DataBrandDetailOutputDto brand) {
        response.setCode(brand.getCode());
        response.setName(brand.getName());
        response.setNamePinyinFull(brand.getNamePinyinFull());
        response.setNamePinyinInitial(brand.getNamePinyinInitial());
    }

    private void fillBrand(ScmBrandConfigListResponseVo response, DataBrandDetailOutputDto brand) {
        response.setCode(brand.getCode());
        response.setName(brand.getName());
        response.setNamePinyinFull(brand.getNamePinyinFull());
        response.setNamePinyinInitial(brand.getNamePinyinInitial());
    }

    private void fillUserNames(List<?> records) {
        Set<String> userIdSet = new HashSet<>();
        for (Object record : records) {
            if (record instanceof ScmBrandConfigDetailResponseVo detail) {
                addIfNotBlank(userIdSet, detail.getCreateBy());
                addIfNotBlank(userIdSet, detail.getUpdateBy());
            } else if (record instanceof ScmBrandConfigListResponseVo item) {
                addIfNotBlank(userIdSet, item.getCreateBy());
                addIfNotBlank(userIdSet, item.getUpdateBy());
            }
        }
        if (userIdSet.isEmpty()) {
            return;
        }
        Map<String, BIamUserDetailOutputDto> userMap = userClient.mapByIdSet(new IdSetRequest(userIdSet));
        if (userMap == null) {
            return;
        }
        for (Object record : records) {
            if (record instanceof ScmBrandConfigDetailResponseVo detail) {
                detail.setCreateName(getUserName(userMap, detail.getCreateBy()));
                detail.setUpdateName(getUserName(userMap, detail.getUpdateBy()));
            } else if (record instanceof ScmBrandConfigListResponseVo item) {
                item.setCreateName(getUserName(userMap, item.getCreateBy()));
                item.setUpdateName(getUserName(userMap, item.getUpdateBy()));
            }
        }
    }

    private void addIfNotBlank(Set<String> idSet, String id) {
        if (StrUtil.isNotBlank(id)) {
            idSet.add(id);
        }
    }

    private String getUserName(Map<String, BIamUserDetailOutputDto> userMap, String userId) {
        BIamUserDetailOutputDto user = userMap.get(userId);
        return user == null ? null : user.getName();
    }
}
