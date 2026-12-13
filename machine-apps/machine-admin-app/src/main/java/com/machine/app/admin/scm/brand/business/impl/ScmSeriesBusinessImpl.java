package com.machine.app.admin.scm.brand.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.admin.scm.brand.business.IScmSeriesBusiness;
import com.machine.app.admin.scm.brand.controller.vo.ScmSeriesBackCategoryItemVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmSeriesCreateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmSeriesQueryListRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmSeriesUpdateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmSeriesUpdateStatusRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmSeriesDetailResponseVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmSeriesListResponseVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmSeriesSimpleListResponseVo;
import com.machine.client.data.brand.IDataBrandClient;
import com.machine.client.data.brand.dto.output.DataBrandDetailOutputDto;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.client.scm.category.dto.output.ScmBackCategoryTreeSimpleOutputDto;
import com.machine.client.scm.series.IScmSeriesClient;
import com.machine.client.scm.series.dto.ScmSeriesBackCategoryItemDto;
import com.machine.client.scm.series.dto.input.ScmSeriesCreateInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesQueryListInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesUpdateInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesUpdateStatusInputDto;
import com.machine.client.scm.series.dto.output.ScmSeriesDetailOutputDto;
import com.machine.client.scm.series.dto.output.ScmSeriesListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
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
public class ScmSeriesBusinessImpl implements IScmSeriesBusiness {

    @Autowired
    private IScmSeriesClient seriesClient;

    @Autowired
    private RedisScmBackCategoryCache cacheScmBackCategory;

    @Autowired
    private IBIamUserClient userClient;

    @Autowired
    private IDataBrandClient dataBrandClient;

    @Override
    public String create(ScmSeriesCreateRequestVo request) {
        ScmSeriesCreateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmSeriesCreateInputDto.class);
        inputDto.setBackCategoryItemList(toBackCategoryItemList(request.getBackCategoryItemList()));
        return seriesClient.create(inputDto);
    }

    @Override
    public void deleteById(IdRequest request) {
        seriesClient.deleteById(request);
    }

    @Override
    public void update(ScmSeriesUpdateRequestVo request) {
        ScmSeriesUpdateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmSeriesUpdateInputDto.class);
        inputDto.setBackCategoryItemList(toBackCategoryItemList(request.getBackCategoryItemList()));
        seriesClient.update(inputDto);
    }

    @Override
    public void updateStatus(ScmSeriesUpdateStatusRequestVo request) {
        seriesClient.updateStatus(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmSeriesUpdateStatusInputDto.class));
    }

    @Override
    public ScmSeriesDetailResponseVo getById(IdRequest request) {
        ScmSeriesDetailOutputDto outputDto = seriesClient.getById(request);
        if (outputDto == null) {
            return null;
        }
        ScmSeriesDetailResponseVo responseVo =
                JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), ScmSeriesDetailResponseVo.class);
        fillBrand(responseVo);
        fillBackCategoryInfo(responseVo.getBackCategoryItemList());
        fillUserNames(List.of(responseVo));
        return responseVo;
    }

    @Override
    public List<ScmSeriesSimpleListResponseVo> listSimple(ScmSeriesQueryListRequestVo request) {
        return listOutputDto(request).stream()
                .map(outputDto -> JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), ScmSeriesSimpleListResponseVo.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<ScmSeriesListResponseVo> listExpand(ScmSeriesQueryListRequestVo request) {
        List<ScmSeriesListOutputDto> outputDtoList = listOutputDto(request);
        if (CollectionUtil.isEmpty(outputDtoList)) {
            return List.of();
        }
        List<ScmSeriesListResponseVo> records = outputDtoList.stream()
                .map(outputDto -> JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), ScmSeriesListResponseVo.class))
                .collect(Collectors.toList());
        fillBrand(request.getBrandId(), records);
        fillUserNames(records);
        return records;
    }

    /** 简要列表与完整列表共用同一查询，差异字段在 business 层组装 */
    private List<ScmSeriesListOutputDto> listOutputDto(ScmSeriesQueryListRequestVo request) {
        ScmSeriesQueryListInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmSeriesQueryListInputDto.class);
        List<ScmSeriesListOutputDto> outputDtoList = seriesClient.list(inputDto);
        return CollectionUtil.isEmpty(outputDtoList) ? List.of() : outputDtoList;
    }

    private List<ScmSeriesBackCategoryItemDto> toBackCategoryItemList(List<ScmSeriesBackCategoryItemVo> itemList) {
        if (itemList == null) {
            return null;
        }
        return JSONUtil.toList(JSONUtil.toJsonStr(itemList), ScmSeriesBackCategoryItemDto.class);
    }

    private void fillBrand(ScmSeriesDetailResponseVo responseVo) {
        if (StrUtil.isBlank(responseVo.getBrandId())) {
            return;
        }
        DataBrandDetailOutputDto brand = dataBrandClient.detail(new IdRequest(responseVo.getBrandId()));
        if (brand != null) {
            responseVo.setBrandCode(brand.getCode());
            responseVo.setBrandName(brand.getName());
        }
    }

    private void fillBrand(String brandId, List<ScmSeriesListResponseVo> records) {
        if (StrUtil.isBlank(brandId) || CollectionUtil.isEmpty(records)) {
            return;
        }
        DataBrandDetailOutputDto brand = dataBrandClient.detail(new IdRequest(brandId));
        if (brand == null) {
            return;
        }
        for (ScmSeriesListResponseVo record : records) {
            record.setBrandCode(brand.getCode());
            record.setBrandName(brand.getName());
        }
    }

    /** 填充关联后台分类的编码与全称（用「-」连接父级名称） */
    private void fillBackCategoryInfo(List<ScmSeriesDetailResponseVo.BackCategorySeriesRelationItem> itemList) {
        if (CollectionUtil.isEmpty(itemList)) {
            return;
        }
        Set<String> backCategoryIdSet = new HashSet<>();
        for (ScmSeriesDetailResponseVo.BackCategorySeriesRelationItem item : itemList) {
            if (StrUtil.isNotBlank(item.getBackCategoryId())) {
                backCategoryIdSet.add(item.getBackCategoryId());
            }
        }
        if (CollectionUtil.isEmpty(backCategoryIdSet)) {
            return;
        }

        ScmBackCategoryTreeSimpleOutputDto tree = cacheScmBackCategory.treeSimple();
        if (tree == null) {
            return;
        }

        Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> nodeListMap =
                TreeUtil.getParentNodeListMap(tree, backCategoryIdSet);
        for (ScmSeriesDetailResponseVo.BackCategorySeriesRelationItem item : itemList) {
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

    private void fillUserNames(List<?> records) {
        Set<String> userIdSet = new HashSet<>();
        for (Object record : records) {
            if (record instanceof ScmSeriesDetailResponseVo detail) {
                addUserId(userIdSet, detail.getCreateBy(), detail.getUpdateBy());
            } else if (record instanceof ScmSeriesListResponseVo item) {
                addUserId(userIdSet, item.getCreateBy(), item.getUpdateBy());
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
            if (record instanceof ScmSeriesDetailResponseVo detail) {
                detail.setCreateName(getUserName(userMap, detail.getCreateBy()));
                detail.setUpdateName(getUserName(userMap, detail.getUpdateBy()));
            } else if (record instanceof ScmSeriesListResponseVo item) {
                item.setCreateName(getUserName(userMap, item.getCreateBy()));
                item.setUpdateName(getUserName(userMap, item.getUpdateBy()));
            }
        }
    }

    private void addUserId(Set<String> userIdSet, String createBy, String updateBy) {
        if (StrUtil.isNotBlank(createBy)) {
            userIdSet.add(createBy);
        }
        if (StrUtil.isNotBlank(updateBy)) {
            userIdSet.add(updateBy);
        }
    }

    private String getUserName(Map<String, BIamUserDetailOutputDto> userMap, String userId) {
        BIamUserDetailOutputDto user = StrUtil.isBlank(userId) ? null : userMap.get(userId);
        return user == null ? null : user.getName();
    }
}
