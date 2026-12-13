package com.machine.app.admin.scm.product.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.admin.scm.product.business.IScmSkuBusiness;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuBatchCreateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuBatchDeleteRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuBatchUpdateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuQueryPageRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuUpdateMediaRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuUpdateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuUpdateStatusRequestVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSkuExpandListResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSkuDetailResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSkuListResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSkuSimpleListResponseVo;
import com.machine.client.scm.attribute.IScmAttributeClient;
import com.machine.client.scm.attribute.IScmAttributeValueClient;
import com.machine.client.scm.attribute.dto.output.ScmAttributeListOutputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeValueDetailOutputDto;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.client.scm.product.IScmSkuClient;
import com.machine.client.scm.product.dto.ScmMediaFileItemDto;
import com.machine.client.scm.product.dto.ScmMediaItemDto;
import com.machine.client.scm.product.dto.ScmSkuItemDto;
import com.machine.client.scm.product.dto.input.ScmSkuBatchCreateInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuBatchDeleteInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuBatchUpdateInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuQueryPageInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuUpdateMediaInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuUpdateStatusInputDto;
import com.machine.client.scm.product.dto.output.ScmSkuListOutputDto;
import com.machine.client.scm.product.dto.output.ScmSkuOutputDto;
import com.machine.sdk.base.envm.scm.product.ScmSkuAttachmentGroupEnum;
import com.machine.app.admin.scm.product.controller.vo.ScmAttributeValueItemVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ScmSkuBusinessImpl implements IScmSkuBusiness {

    @Autowired
    private IScmSkuClient skuClient;

    @Autowired
    private IScmAttributeClient attributeClient;

    @Autowired
    private IScmAttributeValueClient attributeValueClient;

    @Autowired
    private IBIamUserClient userClient;

    @Override
    public void batchCreate(ScmSkuBatchCreateRequestVo request) {
        skuClient.batchCreate(JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmSkuBatchCreateInputDto.class));
    }

    @Override
    public void batchDelete(ScmSkuBatchDeleteRequestVo request) {
        ScmSkuBatchDeleteInputDto inputDto = new ScmSkuBatchDeleteInputDto();
        inputDto.setProductId(request.getProductId());
        inputDto.setSkuIdList(request.getSkuIdList());
        skuClient.batchDelete(inputDto);
    }

    @Override
    public void update(ScmSkuUpdateRequestVo request) {
        // 单个修改复用批量修改的服务端校验与更新逻辑（销售属性不传表示不修改）
        ScmSkuItemDto item = new ScmSkuItemDto();
        item.setId(request.getId());
        item.setCode(request.getCode());
        item.setName(request.getName());
        item.setBarcode(request.getBarcode());
        item.setSalePrice(request.getSalePrice());
        item.setMarketPrice(request.getMarketPrice());
        item.setCostPrice(request.getCostPrice());
        item.setWeight(request.getWeight());
        item.setVolume(request.getVolume());
        item.setStatus(request.getStatus());
        item.setSort(request.getSort());

        ScmSkuBatchUpdateInputDto inputDto = new ScmSkuBatchUpdateInputDto();
        inputDto.setProductId(request.getProductId());
        inputDto.setSkuList(List.of(item));
        skuClient.batchUpdate(inputDto);
    }

    @Override
    public void batchUpdate(ScmSkuBatchUpdateRequestVo request) {
        skuClient.batchUpdate(JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmSkuBatchUpdateInputDto.class));
    }

    @Override
    public void updateMedia(ScmSkuUpdateMediaRequestVo request) {
        ScmSkuUpdateMediaInputDto inputDto = new ScmSkuUpdateMediaInputDto();
        inputDto.setSkuId(request.getSkuId());
        inputDto.setMediaList(buildUpdateMediaList(request, mapExistingAttachment(request.getSkuId())));
        skuClient.updateMedia(inputDto);
    }

    @Override
    public void updateStatus(ScmSkuUpdateStatusRequestVo request) {
        ScmSkuUpdateStatusInputDto inputDto = new ScmSkuUpdateStatusInputDto();
        inputDto.setSkuId(request.getSkuId());
        inputDto.setStatus(request.getStatus());
        skuClient.updateStatus(inputDto);
    }

    @Override
    public ScmSkuDetailResponseVo getById(IdRequest request) {
        ScmSkuOutputDto outputDto = skuClient.getById(request);
        if (null == outputDto) {
            return null;
        }
        ScmSkuDetailResponseVo responseVo =
                JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), ScmSkuDetailResponseVo.class);
        fillAttributeValueName(responseVo.getKeyAttributeList());
        fillAttributeValueName(responseVo.getGeneralAttributeList());
        fillAttributeValueName(responseVo.getAttributeValueList());
        fillUserName(responseVo);
        return responseVo;
    }

    private void fillUserName(ScmSkuDetailResponseVo responseVo) {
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

    /** 属性值只存ID，详情展示时批量补属性名与属性值名 */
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

    @Override
    public List<ScmSkuListResponseVo> listByProductId(IdRequest request) {
        List<ScmSkuOutputDto> list = skuClient.listByProductId(request);
        if (CollectionUtil.isEmpty(list)) {
            return List.of();
        }
        return list.stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmSkuListResponseVo.class))
                .collect(Collectors.toList());
    }

    @Override
    public PageResponse<ScmSkuSimpleListResponseVo> pageSimple(ScmSkuQueryPageRequestVo request) {
        PageResponse<ScmSkuListOutputDto> page = skuClient.selectPage(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmSkuQueryPageInputDto.class));
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<ScmSkuSimpleListResponseVo> records = page.getRecords().stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmSkuSimpleListResponseVo.class))
                .collect(Collectors.toList());
        PageResponse<ScmSkuSimpleListResponseVo> result =
                new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
        result.setSearchAfterToken(page.getSearchAfterToken());
        return result;
    }

    @Override
    public PageResponse<ScmSkuExpandListResponseVo> pageExpand(ScmSkuQueryPageRequestVo request) {
        PageResponse<ScmSkuListOutputDto> page = skuClient.selectPage(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmSkuQueryPageInputDto.class));
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<ScmSkuExpandListResponseVo> records = page.getRecords().stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmSkuExpandListResponseVo.class))
                .collect(Collectors.toList());
        PageResponse<ScmSkuExpandListResponseVo> result =
                new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
        result.setSearchAfterToken(page.getSearchAfterToken());
        return result;
    }

    /**
     * 修改：null=不传（不修改该分组）；空集合=清空该分组；非空=以传入的完整文件ID集合为准
     */
    private List<ScmMediaFileItemDto> buildUpdateMediaList(ScmSkuUpdateMediaRequestVo request,
                                                           Map<String, String> existingAttachmentMap) {
        List<ScmMediaFileItemDto> mediaList = new ArrayList<>();
        appendUpdateMedia(mediaList, request.getMainImageFileIdList(),
                ScmSkuAttachmentGroupEnum.MAIN_IMAGE, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getDetailImageFileIdList(),
                ScmSkuAttachmentGroupEnum.DETAIL_IMAGE, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getSpecSheetFileIdList(),
                ScmSkuAttachmentGroupEnum.SPEC_SHEET, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getCertificateFileIdList(),
                ScmSkuAttachmentGroupEnum.CERTIFICATE, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getQualityReportFileIdList(),
                ScmSkuAttachmentGroupEnum.QUALITY_REPORT, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getNamePlateFileIdList(),
                ScmSkuAttachmentGroupEnum.NAME_PLATE, existingAttachmentMap);
        return mediaList;
    }

    private void appendUpdateMedia(List<ScmMediaFileItemDto> mediaList,
                                   List<String> fileIdList,
                                   ScmSkuAttachmentGroupEnum attachmentGroup,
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
     * 查询SKU现有附件，得到「附件分组 -> 附件ID」映射，用于修改时沿用附件。
     */
    private Map<String, String> mapExistingAttachment(String skuId) {
        ScmSkuOutputDto detail = skuClient.getById(new IdRequest(skuId));
        if (null == detail || CollectionUtil.isEmpty(detail.getMediaList())) {
            return Map.of();
        }
        return detail.getMediaList().stream()
                .filter(item -> StrUtil.isNotBlank(item.getAttachmentGroup()))
                .collect(Collectors.toMap(ScmMediaItemDto::getAttachmentGroup,
                        ScmMediaItemDto::getAttachmentId, (a, b) -> a));
    }
}
