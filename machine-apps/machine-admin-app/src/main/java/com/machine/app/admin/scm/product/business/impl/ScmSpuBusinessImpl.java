package com.machine.app.admin.scm.product.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.admin.scm.product.business.IScmSpuBusiness;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuChangeIdentityRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuCreateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuQueryPageRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuUpdateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuUpdateStatusRequestVo;
import com.machine.app.admin.scm.product.controller.vo.ScmAttributeValueItemVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSpuDetailResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSpuListResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSpuSimpleListResponseVo;
import com.machine.client.data.brand.IDataBrandClient;
import com.machine.client.data.brand.dto.output.DataBrandDetailOutputDto;
import com.machine.client.scm.attribute.IScmAttributeClient;
import com.machine.client.scm.attribute.IScmAttributeValueClient;
import com.machine.client.scm.attribute.dto.output.ScmAttributeListOutputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeValueDetailOutputDto;
import com.machine.client.scm.category.dto.output.ScmBackCategoryTreeSimpleOutputDto;
import com.machine.client.scm.product.IScmSpuClient;
import com.machine.client.scm.product.dto.ScmMediaFileItemDto;
import com.machine.client.scm.product.dto.ScmMediaItemDto;
import com.machine.client.scm.product.dto.input.ScmSpuChangeIdentityInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuCreateInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuQueryPageInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuUpdateInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuUpdateStatusInputDto;
import com.machine.client.scm.product.dto.output.ScmSpuDetailOutputDto;
import com.machine.client.scm.product.dto.output.ScmSpuListOutputDto;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.client.scm.series.IScmSeriesClient;
import com.machine.client.scm.series.dto.output.ScmSeriesDetailOutputDto;
import com.machine.client.scm.series.dto.output.ScmSeriesListOutputDto;
import com.machine.sdk.base.envm.scm.product.ScmSpuAttachmentGroupEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.sdk.base.tool.TreeUtil;
import com.machine.starter.redis.cache.scm.RedisScmBackCategoryCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ScmSpuBusinessImpl implements IScmSpuBusiness {

    @Autowired
    private IScmSpuClient spuClient;

    @Autowired
    private IScmSeriesClient seriesClient;

    @Autowired
    private IDataBrandClient dataBrandClient;

    @Autowired
    private RedisScmBackCategoryCache cacheScmBackCategory;

    @Autowired
    private IScmAttributeClient attributeClient;

    @Autowired
    private IScmAttributeValueClient attributeValueClient;

    @Autowired
    private IBIamUserClient userClient;

    @Override
    public String create(ScmSpuCreateRequestVo request) {
        ScmSpuCreateInputDto inputDto = new ScmSpuCreateInputDto();
        inputDto.setCategoryId(request.getCategoryId());
        inputDto.setBrandId(request.getBrandId());
        inputDto.setSeriesId(request.getSeriesId());
        inputDto.setName(request.getName());
        inputDto.setSort(request.getSort());
        inputDto.setAttributeValueList(request.getAttributeValueList());
        inputDto.setMediaList(buildCreateMediaList(request));
        inputDto.setFeatures(request.getFeatures());
        return spuClient.create(inputDto);
    }

    @Override
    public void deleteById(IdRequest request) {
        spuClient.deleteById(request);
    }

    @Override
    public void update(ScmSpuUpdateRequestVo request) {
        ScmSpuUpdateInputDto inputDto = new ScmSpuUpdateInputDto();
        inputDto.setId(request.getId());
        inputDto.setName(request.getName());
        inputDto.setSeriesId(request.getSeriesId());
        inputDto.setSort(request.getSort());
        if (hasMediaField(request)) {
            List<ScmMediaFileItemDto> mediaList = buildUpdateMediaList(request, mapExistingAttachment(request.getId()));
            inputDto.setMediaList(CollectionUtil.isEmpty(mediaList) ? null : mediaList);
        }
        inputDto.setFeatures(request.getFeatures());
        spuClient.update(inputDto);
    }

    @Override
    public void updateStatus(ScmSpuUpdateStatusRequestVo request) {
        ScmSpuUpdateStatusInputDto inputDto = new ScmSpuUpdateStatusInputDto();
        inputDto.setId(request.getId());
        inputDto.setStatus(request.getStatus());
        spuClient.updateStatus(inputDto);
    }

    @Override
    public void changeIdentity(ScmSpuChangeIdentityRequestVo request) {
        ScmSpuChangeIdentityInputDto inputDto = new ScmSpuChangeIdentityInputDto();
        inputDto.setId(request.getId());
        inputDto.setCategoryId(request.getCategoryId());
        inputDto.setBrandId(request.getBrandId());
        inputDto.setSeriesId(request.getSeriesId());
        inputDto.setCode(request.getCode());
        inputDto.setAttributeValueList(request.getAttributeValueList());
        spuClient.changeIdentity(inputDto);
    }

    @Override
    public void submitAudit(IdRequest request) {
        spuClient.submitAudit(request);
    }

    @Override
    public void withdrawAudit(IdRequest request) {
        spuClient.withdrawAudit(request);
    }

    @Override
    public ScmSpuDetailResponseVo getById(IdRequest request) {
        ScmSpuDetailOutputDto outputDto = spuClient.getById(request);
        if (outputDto == null) {
            return null;
        }
        ScmSpuDetailResponseVo responseVo =
                JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), ScmSpuDetailResponseVo.class);
        if (StrUtil.isNotBlank(outputDto.getBrandId())) {
            DataBrandDetailOutputDto brand = dataBrandClient.detail(new IdRequest(outputDto.getBrandId()));
            responseVo.setBrandName(null == brand ? null : brand.getName());
        }
        fillSeriesName(responseVo);
        fillCategoryFullName(responseVo);
        fillAttributeValueName(responseVo.getAttributeValueList());
        fillUserName(responseVo);
        return responseVo;
    }

    private void fillUserName(ScmSpuDetailResponseVo responseVo) {
        Set<String> userIdSet = new HashSet<>();
        if (StrUtil.isNotBlank(responseVo.getCreateBy())) {
            userIdSet.add(responseVo.getCreateBy());
        }
        if (StrUtil.isNotBlank(responseVo.getUpdateBy())) {
            userIdSet.add(responseVo.getUpdateBy());
        }
        if (userIdSet.isEmpty()) {
            return;
        }
        Map<String, BIamUserDetailOutputDto> userMap = userClient.mapByIdSet(new IdSetRequest(userIdSet));
        if (null == userMap) {
            return;
        }
        BIamUserDetailOutputDto createUser = userMap.get(responseVo.getCreateBy());
        responseVo.setCreateName(null == createUser ? null : createUser.getName());
        BIamUserDetailOutputDto updateUser = userMap.get(responseVo.getUpdateBy());
        responseVo.setUpdateName(null == updateUser ? null : updateUser.getName());
    }

    @Override
    public PageResponse<ScmSpuSimpleListResponseVo> pageSimple(ScmSpuQueryPageRequestVo request) {
        PageResponse<ScmSpuListOutputDto> page = spuClient.selectPage(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmSpuQueryPageInputDto.class));
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<ScmSpuSimpleListResponseVo> records = page.getRecords().stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmSpuSimpleListResponseVo.class))
                .collect(Collectors.toList());
        fillSimpleBrandName(records);
        fillSimpleCategoryFullName(records);
        PageResponse<ScmSpuSimpleListResponseVo> result =
                new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
        result.setSearchAfterToken(page.getSearchAfterToken());
        return result;
    }

    @Override
    public PageResponse<ScmSpuListResponseVo> pageExpand(ScmSpuQueryPageRequestVo request) {
        PageResponse<ScmSpuListOutputDto> page = spuClient.selectPage(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmSpuQueryPageInputDto.class));
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<ScmSpuListResponseVo> records = page.getRecords().stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmSpuListResponseVo.class))
                .collect(Collectors.toList());
        fillBrandName(records);
        fillSeriesName(records);
        fillCategoryFullName(records);
        PageResponse<ScmSpuListResponseVo> result =
                new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
        result.setSearchAfterToken(page.getSearchAfterToken());
        return result;
    }

    /**
     * 是否提交了媒体字段：未提交任何分组时不查询现有附件，避免无谓的远程调用
     */
    private boolean hasMediaField(ScmSpuUpdateRequestVo request) {
        return null != request.getMainImageFileIdList()
                || null != request.getScrollImageFileIdList()
                || null != request.getDetailImageFileIdList()
                || null != request.getMainVideoFileIdList()
                || null != request.getDetailVideoFileIdList();
    }

    /**
     * 新增：只处理携带文件的分组
     */
    private List<ScmMediaFileItemDto> buildCreateMediaList(ScmSpuCreateRequestVo request) {
        List<ScmMediaFileItemDto> mediaList = new ArrayList<>();
        appendCreateMedia(mediaList, request.getMainImageFileIdList(), ScmSpuAttachmentGroupEnum.MAIN_IMAGE);
        appendCreateMedia(mediaList, request.getScrollImageFileIdList(), ScmSpuAttachmentGroupEnum.SCROLL_IMAGE);
        appendCreateMedia(mediaList, request.getDetailImageFileIdList(), ScmSpuAttachmentGroupEnum.DETAIL_IMAGE);
        appendCreateMedia(mediaList, request.getMainVideoFileIdList(), ScmSpuAttachmentGroupEnum.MAIN_VIDEO);
        appendCreateMedia(mediaList, request.getDetailVideoFileIdList(), ScmSpuAttachmentGroupEnum.DETAIL_VIDEO);
        return mediaList;
    }

    private void appendCreateMedia(List<ScmMediaFileItemDto> mediaList,
                                   List<String> fileIdList,
                                   ScmSpuAttachmentGroupEnum attachmentGroup) {
        List<ScmMediaFileItemDto.FileTempItem> fileTempList = buildFileTempList(fileIdList);
        if (CollectionUtil.isEmpty(fileTempList)) {
            return;
        }
        ScmMediaFileItemDto media = new ScmMediaFileItemDto();
        media.setAttachmentGroup(attachmentGroup.name());
        media.setFileTempList(fileTempList);
        mediaList.add(media);
    }

    /**
     * 修改：null=不传（不修改该分组）；空集合=清空该分组；非空=以传入的完整文件ID集合为准
     */
    private List<ScmMediaFileItemDto> buildUpdateMediaList(ScmSpuUpdateRequestVo request,
                                                           Map<String, String> existingAttachmentMap) {
        List<ScmMediaFileItemDto> mediaList = new ArrayList<>();
        appendUpdateMedia(mediaList, request.getMainImageFileIdList(), ScmSpuAttachmentGroupEnum.MAIN_IMAGE, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getScrollImageFileIdList(), ScmSpuAttachmentGroupEnum.SCROLL_IMAGE, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getDetailImageFileIdList(), ScmSpuAttachmentGroupEnum.DETAIL_IMAGE, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getMainVideoFileIdList(), ScmSpuAttachmentGroupEnum.MAIN_VIDEO, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getDetailVideoFileIdList(), ScmSpuAttachmentGroupEnum.DETAIL_VIDEO, existingAttachmentMap);
        return mediaList;
    }

    private void appendUpdateMedia(List<ScmMediaFileItemDto> mediaList,
                                   List<String> fileIdList,
                                   ScmSpuAttachmentGroupEnum attachmentGroup,
                                   Map<String, String> existingAttachmentMap) {
        if (null == fileIdList) {
            return;
        }
        String existingAttachmentId = existingAttachmentMap.get(attachmentGroup.name());
        List<ScmMediaFileItemDto.FileTempItem> fileTempList = buildFileTempList(fileIdList);
        // 分组原本没有附件时，清空无需提交
        if (CollectionUtil.isEmpty(fileTempList) && StrUtil.isBlank(existingAttachmentId)) {
            return;
        }
        ScmMediaFileItemDto media = new ScmMediaFileItemDto();
        media.setAttachmentGroup(attachmentGroup.name());
        media.setAttachmentId(existingAttachmentId);
        media.setFileTempList(fileTempList);
        mediaList.add(media);
    }

    private List<ScmMediaFileItemDto.FileTempItem> buildFileTempList(List<String> fileIdList) {
        if (CollectionUtil.isEmpty(fileIdList)) {
            return List.of();
        }
        List<ScmMediaFileItemDto.FileTempItem> fileTempList = new ArrayList<>(fileIdList.size());
        long sort = fileIdList.size();
        for (String fileId : fileIdList) {
            if (StrUtil.isBlank(fileId)) {
                continue;
            }
            ScmMediaFileItemDto.FileTempItem fileTemp = new ScmMediaFileItemDto.FileTempItem();
            fileTemp.setFileId(fileId);
            fileTemp.setSort(sort--);
            fileTempList.add(fileTemp);
        }
        return fileTempList;
    }

    /**
     * 查询SPU现有媒体，得到「媒体分组 -> 附件ID」映射，用于修改时沿用附件。
     */
    private Map<String, String> mapExistingAttachment(String spuId) {
        ScmSpuDetailOutputDto detail = spuClient.getById(new IdRequest(spuId));
        if (null == detail || CollectionUtil.isEmpty(detail.getMediaList())) {
            return Map.of();
        }
        return detail.getMediaList().stream()
                .filter(item -> StrUtil.isNotBlank(item.getAttachmentGroup()))
                .collect(Collectors.toMap(ScmMediaItemDto::getAttachmentGroup,
                        ScmMediaItemDto::getAttachmentId, (a, b) -> a));
    }

    private void fillAttributeValueName(List<ScmAttributeValueItemVo> itemList) {
        if (CollectionUtil.isEmpty(itemList)) {
            return;
        }
        Set<String> attributeIdSet = itemList.stream()
                .map(ScmAttributeValueItemVo::getAttributeId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        Map<String, String> attributeNameMap = Map.of();
        if (CollectionUtil.isNotEmpty(attributeIdSet)) {
            List<ScmAttributeListOutputDto> attributeList =
                    attributeClient.listByIdSet(new IdSetRequest(attributeIdSet));
            if (CollectionUtil.isNotEmpty(attributeList)) {
                attributeNameMap = attributeList.stream()
                        .collect(Collectors.toMap(ScmAttributeListOutputDto::getId,
                                ScmAttributeListOutputDto::getName, (a, b) -> a));
            }
        }
        for (ScmAttributeValueItemVo item : itemList) {
            item.setAttributeName(attributeNameMap.get(item.getAttributeId()));
            if (StrUtil.isBlank(item.getAttributeValueId())) {
                continue;
            }
            ScmAttributeValueDetailOutputDto value =
                    attributeValueClient.getById(new IdRequest(item.getAttributeValueId()));
            item.setAttributeValueName(null == value ? null : value.getName());
        }
    }

    private void fillBrandName(List<ScmSpuListResponseVo> records) {
        Set<String> brandIdSet = records.stream()
                .map(ScmSpuListResponseVo::getBrandId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        Map<String, String> brandNameMap = mapBrandName(brandIdSet);
        if (CollectionUtil.isEmpty(brandNameMap)) {
            return;
        }
        for (ScmSpuListResponseVo record : records) {
            record.setBrandName(brandNameMap.get(record.getBrandId()));
        }
    }

    private void fillSimpleBrandName(List<ScmSpuSimpleListResponseVo> records) {
        Set<String> brandIdSet = records.stream()
                .map(ScmSpuSimpleListResponseVo::getBrandId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        Map<String, String> brandNameMap = mapBrandName(brandIdSet);
        if (CollectionUtil.isEmpty(brandNameMap)) {
            return;
        }
        for (ScmSpuSimpleListResponseVo record : records) {
            record.setBrandName(brandNameMap.get(record.getBrandId()));
        }
    }

    private Map<String, String> mapBrandName(Set<String> brandIdSet) {
        if (CollectionUtil.isEmpty(brandIdSet)) {
            return Map.of();
        }
        Map<String, DataBrandDetailOutputDto> brandMap = dataBrandClient.mapByIdSet(new IdSetRequest(brandIdSet));
        if (CollectionUtil.isEmpty(brandMap)) {
            return Map.of();
        }
        return brandMap.entrySet().stream()
                .filter(entry -> null != entry.getValue())
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().getName(), (a, b) -> a));
    }

    private void fillSeriesName(List<ScmSpuListResponseVo> records) {
        Set<String> seriesIdSet = records.stream()
                .map(ScmSpuListResponseVo::getSeriesId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        if (CollectionUtil.isEmpty(seriesIdSet)) {
            return;
        }
        List<ScmSeriesListOutputDto> seriesList = seriesClient.listByIdSet(new IdSetRequest(seriesIdSet));
        if (CollectionUtil.isEmpty(seriesList)) {
            return;
        }
        Map<String, ScmSeriesListOutputDto> seriesMap = seriesList.stream()
                .collect(Collectors.toMap(ScmSeriesListOutputDto::getId, item -> item, (a, b) -> a));
        for (ScmSpuListResponseVo record : records) {
            ScmSeriesListOutputDto series = seriesMap.get(record.getSeriesId());
            if (null != series) {
                record.setSeriesCode(series.getCode());
                record.setSeriesName(series.getName());
            }
        }
    }

    private void fillSeriesName(ScmSpuDetailResponseVo responseVo) {
        if (StrUtil.isBlank(responseVo.getSeriesId())) {
            return;
        }
        ScmSeriesDetailOutputDto series = seriesClient.getById(new IdRequest(responseVo.getSeriesId()));
        if (null == series) {
            return;
        }
        responseVo.setSeriesCode(series.getCode());
        responseVo.setSeriesName(series.getName());
    }

    private void fillCategoryFullName(List<ScmSpuListResponseVo> records) {
        Set<String> categoryIdSet = records.stream()
                .map(ScmSpuListResponseVo::getCategoryId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        if (CollectionUtil.isEmpty(categoryIdSet)) {
            return;
        }
        Map<String, String> categoryFullNameMap = mapCategoryFullName(categoryIdSet);
        for (ScmSpuListResponseVo record : records) {
            record.setCategoryFullName(categoryFullNameMap.get(record.getCategoryId()));
        }
    }

    private void fillSimpleCategoryFullName(List<ScmSpuSimpleListResponseVo> records) {
        Set<String> categoryIdSet = records.stream()
                .map(ScmSpuSimpleListResponseVo::getCategoryId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        if (CollectionUtil.isEmpty(categoryIdSet)) {
            return;
        }
        Map<String, String> categoryFullNameMap = mapCategoryFullName(categoryIdSet);
        for (ScmSpuSimpleListResponseVo record : records) {
            record.setCategoryFullName(categoryFullNameMap.get(record.getCategoryId()));
        }
    }

    private void fillCategoryFullName(ScmSpuDetailResponseVo responseVo) {
        if (StrUtil.isBlank(responseVo.getCategoryId())) {
            return;
        }
        Map<String, String> categoryFullNameMap = mapCategoryFullName(Set.of(responseVo.getCategoryId()));
        responseVo.setCategoryFullName(categoryFullNameMap.get(responseVo.getCategoryId()));
    }

    /**
     * 后台分类全称映射：一级类目-…-当前类目（去掉顶层虚拟分类）
     */
    private Map<String, String> mapCategoryFullName(Set<String> categoryIdSet) {
        Map<String, String> categoryFullNameMap = new HashMap<>();
        ScmBackCategoryTreeSimpleOutputDto tree = cacheScmBackCategory.treeSimple();
        if (null == tree) {
            return categoryFullNameMap;
        }
        Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> nodeListMap =
                TreeUtil.getParentNodeListMap(tree, categoryIdSet);
        for (String categoryId : categoryIdSet) {
            List<ScmBackCategoryTreeSimpleOutputDto> nodeList = nodeListMap.get(categoryId);
            if (CollectionUtil.isNotEmpty(nodeList)) {
                // 去掉顶层虚拟分类
                nodeList = nodeList.subList(1, nodeList.size());
            }
            categoryFullNameMap.put(categoryId, joinCategoryName(nodeList));
        }
        return categoryFullNameMap;
    }

    private String joinCategoryName(List<ScmBackCategoryTreeSimpleOutputDto> nodeList) {
        if (CollectionUtil.isEmpty(nodeList)) {
            return null;
        }
        return nodeList.stream()
                .map(ScmBackCategoryTreeSimpleOutputDto::getName)
                .collect(Collectors.joining("-"));
    }
}
