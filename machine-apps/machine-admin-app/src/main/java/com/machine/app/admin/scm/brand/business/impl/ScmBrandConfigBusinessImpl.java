package com.machine.app.admin.scm.brand.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.admin.data.brand.controller.vo.response.DataBrandSimpleListResponseVo;
import com.machine.app.admin.scm.brand.business.IScmBrandConfigBusiness;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigCreateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigQueryPageRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigSelectableBrandQueryRequestVo;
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
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateBackCategoryInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateStatusInputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigBackCategoryRelationOutputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigDetailOutputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigListOutputDto;
import com.machine.client.search.brand.ISearchBrandClient;
import com.machine.client.search.brand.dto.input.BrandDataCondition;
import com.machine.client.search.brand.dto.input.BrandSearchPageInputDto;
import com.machine.client.search.brand.dto.input.ScmBrandCondition;
import com.machine.sdk.base.envm.data.brand.DataBrandConfigStateEnum;
import com.machine.sdk.base.envm.search.brand.BrandIndexDomainEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.sdk.base.tool.TreeUtil;
import com.machine.starter.redis.cache.scm.RedisScmBackCategoryCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.machine.sdk.base.constant.CommonDataConstant.BrandCategory.DATA_BRAND_CATEGORY_VIRTUAL_NODE;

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

    @Autowired
    private ISearchBrandClient searchBrandClient;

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

    /**
     * 由搜索服务裁决「跨域筛选 + 排序 + 分页」，再按品牌ID批量回填各域字段
     */
    @Override
    public PageResponse<ScmBrandConfigListResponseVo> pageExpand(ScmBrandConfigQueryPageRequestVo request) {
        PageResponse<String> idPage = searchBrandClient.pageIds(buildSearchInput(request));
        if (CollectionUtil.isEmpty(idPage.getRecords())) {
            PageResponse<ScmBrandConfigListResponseVo> empty =
                    new PageResponse<>(idPage.getCurrent(), idPage.getSize(), idPage.getTotal());
            empty.setSearchAfterToken(idPage.getSearchAfterToken());
            return empty;
        }

        Set<String> brandIdSet = new HashSet<>(idPage.getRecords());
        IdSetRequest idSetRequest = new IdSetRequest(brandIdSet);

        Map<String, ScmBrandConfigListOutputDto> configMap = brandConfigClient.listByBrandIdSet(idSetRequest).stream()
                .collect(Collectors.toMap(ScmBrandConfigListOutputDto::getBrandId, item -> item, (a, b) -> a));
        Map<String, DataBrandDetailOutputDto> brandMap = dataBrandClient.mapByIdSet(idSetRequest);

        List<ScmBrandConfigListResponseVo> records = new ArrayList<>(idPage.getRecords().size());
        for (String brandId : idPage.getRecords()) {
            ScmBrandConfigListOutputDto config = configMap.get(brandId);
            if (null == config) {
                // 索引与库短暂不一致时跳过，最终由对账任务修复
                continue;
            }
            ScmBrandConfigListResponseVo vo =
                    JSONUtil.toBean(JSONUtil.toJsonStr(config), ScmBrandConfigListResponseVo.class);
            DataBrandDetailOutputDto brand = null == brandMap ? null : brandMap.get(brandId);
            if (null != brand) {
                fillBrand(vo, brand);
            }
            records.add(vo);
        }

        fillBackCategoryNumber(records);
        fillUserNames(records);

        PageResponse<ScmBrandConfigListResponseVo> page =
                new PageResponse<>(idPage.getCurrent(), idPage.getSize(), idPage.getTotal(), records);
        page.setSearchAfterToken(idPage.getSearchAfterToken());
        return page;
    }

    @Override
    public PageResponse<DataBrandSimpleListResponseVo> pageSelectable(ScmBrandConfigSelectableBrandQueryRequestVo request) {
        PageResponse<String> idPage = searchBrandClient.pageIds(buildSelectableSearchInput(request));
        if (CollectionUtil.isEmpty(idPage.getRecords())) {
            PageResponse<DataBrandSimpleListResponseVo> empty =
                    new PageResponse<>(idPage.getCurrent(), idPage.getSize(), idPage.getTotal());
            empty.setSearchAfterToken(idPage.getSearchAfterToken());
            return empty;
        }

        Map<String, DataBrandDetailOutputDto> brandMap =
                dataBrandClient.mapByIdSet(new IdSetRequest(new HashSet<>(idPage.getRecords())));
        List<DataBrandSimpleListResponseVo> records = new ArrayList<>(idPage.getRecords().size());
        for (String brandId : idPage.getRecords()) {
            DataBrandDetailOutputDto brand = null == brandMap ? null : brandMap.get(brandId);
            if (null != brand) {
                records.add(JSONUtil.toBean(JSONUtil.toJsonStr(brand), DataBrandSimpleListResponseVo.class));
            }
        }
        fillSimpleHasChildren(records);

        PageResponse<DataBrandSimpleListResponseVo> page =
                new PageResponse<>(idPage.getCurrent(), idPage.getSize(), idPage.getTotal(), records);
        page.setSearchAfterToken(idPage.getSearchAfterToken());
        return page;
    }

    private BrandSearchPageInputDto buildSearchInput(ScmBrandConfigQueryPageRequestVo request) {
        BrandSearchPageInputDto inputDto = new BrandSearchPageInputDto();
        inputDto.setCurrent(request.getCurrent());
        inputDto.setSize(request.getSize());
        inputDto.setSearchAfterToken(request.getSearchAfterToken());
        // 只返回已建立 SCM 配置的品牌
        inputDto.setDomain(BrandIndexDomainEnum.SCM);
        inputDto.setConfigState(DataBrandConfigStateEnum.CONFIGURED);

        BrandDataCondition data = new BrandDataCondition();
        data.setCode(request.getCode());
        data.setName(request.getName());
        data.setNamePinyinFull(request.getNamePinyinFull());
        data.setNamePinyinInitial(request.getNamePinyinInitial());
        data.setNameEn(request.getNameEn());
        inputDto.setData(data);

        ScmBrandCondition scm = new ScmBrandCondition();
        scm.setStatus(request.getStatus());
        scm.setBackCategoryIdSet(request.getBackCategoryIdSet());
        scm.setCreateStartTime(request.getCreateStartTime());
        scm.setCreateEndTime(request.getCreateEndTime());
        scm.setUpdateStartTime(request.getUpdateStartTime());
        scm.setUpdateEndTime(request.getUpdateEndTime());
        inputDto.setScm(scm);
        return inputDto;
    }

    private BrandSearchPageInputDto buildSelectableSearchInput(ScmBrandConfigSelectableBrandQueryRequestVo request) {
        BrandSearchPageInputDto inputDto = new BrandSearchPageInputDto();
        inputDto.setCurrent(request.getCurrent());
        inputDto.setSize(request.getSize());
        inputDto.setSearchAfterToken(request.getSearchAfterToken());
        inputDto.setDomain(BrandIndexDomainEnum.SCM);
        inputDto.setConfigState(request.getConfigState());

        BrandDataCondition data = new BrandDataCondition();
        data.setCode(request.getCode());
        data.setName(request.getName());
        data.setNameEn(request.getNameEn());
        data.setNamePinyinFull(request.getNamePinyinFull());
        data.setNamePinyinInitial(request.getNamePinyinInitial());
        data.setStatus(request.getStatus());
        data.setCategoryIdSet(request.getCategoryIdSet());
        data.setCreateUserIdSet(request.getCreateUserIdSet());
        data.setUpdateUserIdSet(request.getUpdateUserIdSet());
        // 选中【未分配】虚拟节点时，转为「未分配分类」条件；与真实分类一起选中时取并集
        if (CollectionUtil.isNotEmpty(request.getCategoryIdSet())
                && request.getCategoryIdSet().contains(DATA_BRAND_CATEGORY_VIRTUAL_NODE)) {
            Set<String> categoryIdSet = new LinkedHashSet<>(request.getCategoryIdSet());
            categoryIdSet.remove(DATA_BRAND_CATEGORY_VIRTUAL_NODE);
            data.setCategoryIdSet(categoryIdSet);
            data.setUnassignedCategory(true);
        }
        inputDto.setData(data);

        // 按后台分类收窄可选品牌：与品牌配置列表共用 scm.backCategoryPathIds 过滤（传父级时命中其子孙类目）
        if (CollectionUtil.isNotEmpty(request.getBackCategoryIdSet())) {
            ScmBrandCondition scm = new ScmBrandCondition();
            scm.setBackCategoryIdSet(request.getBackCategoryIdSet());
            inputDto.setScm(scm);
        }
        return inputDto;
    }

    private void fillSimpleHasChildren(List<DataBrandSimpleListResponseVo> records) {
        if (CollectionUtil.isEmpty(records)) {
            return;
        }
        Set<String> brandIdSet = records.stream()
                .map(DataBrandSimpleListResponseVo::getId)
                .collect(Collectors.toSet());
        Set<String> hasChildrenIdSet = dataBrandClient.listHasChildrenIdSet(new IdSetRequest(brandIdSet));
        for (DataBrandSimpleListResponseVo record : records) {
            record.setHasChildren(CollectionUtil.isNotEmpty(hasChildrenIdSet) && hasChildrenIdSet.contains(record.getId()));
        }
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
                userIdSet.add(detail.getCreateBy());
                userIdSet.add(detail.getUpdateBy());
            } else if (record instanceof ScmBrandConfigListResponseVo item) {
                userIdSet.add(item.getCreateBy());
                userIdSet.add(item.getUpdateBy());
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
                detail.setCreateName(userMap.get(detail.getCreateBy()).getName());
                detail.setUpdateName(userMap.get(detail.getUpdateBy()).getName());
            } else if (record instanceof ScmBrandConfigListResponseVo item) {
                item.setCreateName(userMap.get(item.getCreateBy()).getName());
                item.setUpdateName(userMap.get(item.getUpdateBy()).getName());
            }
        }
    }
}
