package com.machine.app.admin.scm.product.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.admin.scm.product.business.IScmProductBusiness;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductCreateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductOffSaleRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductQueryPageRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductUpdateFreightTemplateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductUpdateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmProductDetailResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmProductListResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmProductSimpleListResponseVo;
import com.machine.client.data.merchant.IDataMerchantClient;
import com.machine.client.data.merchant.dto.output.DataMerchantDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantListOutputDto;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.client.scm.product.IScmProductClient;
import com.machine.client.scm.product.IScmSpuClient;
import com.machine.client.scm.product.dto.ScmMediaFileItemDto;
import com.machine.client.scm.product.dto.ScmMediaItemDto;
import com.machine.client.scm.product.dto.input.ScmProductCreateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductQueryPageInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateFreightTemplateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateSaleStatusInputDto;
import com.machine.client.scm.product.dto.output.ScmProductDetailOutputDto;
import com.machine.client.scm.product.dto.output.ScmProductListOutputDto;
import com.machine.client.scm.product.dto.output.ScmSpuDetailOutputDto;
import com.machine.client.scm.product.dto.output.ScmSpuListOutputDto;
import com.machine.sdk.base.envm.scm.product.ScmProductAttachmentGroupEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductSaleStatusEnum;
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
public class ScmProductBusinessImpl implements IScmProductBusiness {

    @Autowired
    private IScmProductClient productClient;

    @Autowired
    private IScmSpuClient spuClient;

    @Autowired
    private IDataMerchantClient dataMerchantClient;

    @Autowired
    private IBIamUserClient userClient;

    @Override
    public String create(ScmProductCreateRequestVo request) {
        ScmProductCreateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmProductCreateInputDto.class);
        inputDto.setMediaList(buildCreateMediaList(request));
        return productClient.create(inputDto);
    }

    @Override
    public void deleteById(IdRequest request) {
        productClient.deleteById(request);
    }

    @Override
    public void update(ScmProductUpdateRequestVo request) {
        ScmProductUpdateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmProductUpdateInputDto.class);
        if (hasMediaField(request)) {
            List<ScmMediaFileItemDto> mediaList = buildUpdateMediaList(request, mapExistingAttachment(request.getId()));
            inputDto.setMediaList(CollectionUtil.isEmpty(mediaList) ? null : mediaList);
        }
        productClient.update(inputDto);
    }

    @Override
    public void updateFreightTemplate(ScmProductUpdateFreightTemplateRequestVo request) {
        ScmProductUpdateFreightTemplateInputDto inputDto = new ScmProductUpdateFreightTemplateInputDto();
        inputDto.setId(request.getId());
        inputDto.setFreightTemplateId(request.getFreightTemplateId());
        productClient.updateFreightTemplate(inputDto);
    }

    @Override
    public void submitAudit(IdRequest request) {
        productClient.submitAudit(request);
    }

    @Override
    public void withdrawAudit(IdRequest request) {
        productClient.withdrawAudit(request);
    }

    @Override
    public void onSale(IdRequest request) {
        productClient.updateSaleStatus(
                buildSaleStatusInput(request.getId(), ScmProductSaleStatusEnum.ON_SALE, null));
    }

    @Override
    public void offSale(ScmProductOffSaleRequestVo request) {
        productClient.updateSaleStatus(
                buildSaleStatusInput(request.getId(), ScmProductSaleStatusEnum.OFF_SHELF, request.getReason()));
    }

    @Override
    public void systemOffSale(ScmProductOffSaleRequestVo request) {
        productClient.updateSaleStatus(
                buildSaleStatusInput(request.getId(), ScmProductSaleStatusEnum.AUTO_OFF, request.getReason()));
    }

    @Override
    public ScmProductDetailResponseVo getById(IdRequest request) {
        ScmProductDetailOutputDto outputDto = productClient.getById(request);
        if (outputDto == null) {
            return null;
        }
        ScmProductDetailResponseVo responseVo =
                JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), ScmProductDetailResponseVo.class);
        fillSpuInfo(responseVo);
        fillMerchantInfo(responseVo);
        fillUserName(responseVo);
        return responseVo;
    }

    @Override
    public PageResponse<ScmProductSimpleListResponseVo> pageSimple(ScmProductQueryPageRequestVo request) {
        PageResponse<ScmProductListOutputDto> page = productClient.selectPage(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmProductQueryPageInputDto.class));
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<ScmProductSimpleListResponseVo> records = page.getRecords().stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmProductSimpleListResponseVo.class))
                .collect(Collectors.toList());
        fillSimpleSpuInfo(records);
        fillSimpleMerchantInfo(records);
        PageResponse<ScmProductSimpleListResponseVo> result =
                new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
        result.setSearchAfterToken(page.getSearchAfterToken());
        return result;
    }

    private void fillSimpleSpuInfo(List<ScmProductSimpleListResponseVo> records) {
        Set<String> spuIdSet = records.stream()
                .map(ScmProductSimpleListResponseVo::getSpuId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        if (spuIdSet.isEmpty()) {
            return;
        }
        List<ScmSpuListOutputDto> spuList = spuClient.listByIdSet(new IdSetRequest(spuIdSet));
        if (CollectionUtil.isEmpty(spuList)) {
            return;
        }
        Map<String, ScmSpuListOutputDto> spuMap = spuList.stream()
                .collect(Collectors.toMap(ScmSpuListOutputDto::getId, item -> item, (a, b) -> a));
        for (ScmProductSimpleListResponseVo record : records) {
            ScmSpuListOutputDto spu = spuMap.get(record.getSpuId());
            if (null != spu) {
                record.setSpuCode(spu.getCode());
                record.setSpuName(spu.getName());
            }
        }
    }

    private void fillSimpleMerchantInfo(List<ScmProductSimpleListResponseVo> records) {
        Set<String> merchantIdSet = records.stream()
                .map(ScmProductSimpleListResponseVo::getMerchantId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        if (merchantIdSet.isEmpty()) {
            return;
        }
        Map<String, DataMerchantListOutputDto> merchantMap =
                dataMerchantClient.mapByIdSet(new IdSetRequest(merchantIdSet));
        if (CollectionUtil.isEmpty(merchantMap)) {
            return;
        }
        for (ScmProductSimpleListResponseVo record : records) {
            DataMerchantListOutputDto merchant = merchantMap.get(record.getMerchantId());
            if (null != merchant) {
                record.setMerchantName(merchant.getName());
            }
        }
    }

    @Override
    public PageResponse<ScmProductListResponseVo> pageExpand(ScmProductQueryPageRequestVo request) {
        PageResponse<ScmProductListOutputDto> page = productClient.selectPage(
                JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmProductQueryPageInputDto.class));
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<ScmProductListResponseVo> records = page.getRecords().stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmProductListResponseVo.class))
                .collect(Collectors.toList());
        fillSpuInfo(records);
        fillMerchantInfo(records);
        fillUserName(records);
        PageResponse<ScmProductListResponseVo> result =
                new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
        result.setSearchAfterToken(page.getSearchAfterToken());
        return result;
    }

    private void fillSpuInfo(ScmProductDetailResponseVo responseVo) {
        if (StrUtil.isBlank(responseVo.getSpuId())) {
            return;
        }
        ScmSpuDetailOutputDto spu = spuClient.getById(new IdRequest(responseVo.getSpuId()));
        if (null == spu) {
            return;
        }
        responseVo.setSpuCode(spu.getCode());
        responseVo.setSpuName(spu.getName());
    }

    private void fillMerchantInfo(ScmProductDetailResponseVo responseVo) {
        if (StrUtil.isBlank(responseVo.getMerchantId())) {
            return;
        }
        DataMerchantDetailOutputDto merchant =
                dataMerchantClient.detail(new IdRequest(responseVo.getMerchantId()));
        if (null == merchant) {
            return;
        }
        responseVo.setMerchantName(merchant.getName());
    }

    private void fillSpuInfo(List<ScmProductListResponseVo> records) {
        Set<String> spuIdSet = records.stream()
                .map(ScmProductListResponseVo::getSpuId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        if (spuIdSet.isEmpty()) {
            return;
        }
        List<ScmSpuListOutputDto> spuList = spuClient.listByIdSet(new IdSetRequest(spuIdSet));
        if (CollectionUtil.isEmpty(spuList)) {
            return;
        }
        Map<String, ScmSpuListOutputDto> spuMap = spuList.stream()
                .collect(Collectors.toMap(ScmSpuListOutputDto::getId, item -> item, (a, b) -> a));
        for (ScmProductListResponseVo record : records) {
            ScmSpuListOutputDto spu = spuMap.get(record.getSpuId());
            if (null != spu) {
                record.setSpuCode(spu.getCode());
                record.setSpuName(spu.getName());
            }
        }
    }

    private void fillMerchantInfo(List<ScmProductListResponseVo> records) {
        Set<String> merchantIdSet = records.stream()
                .map(ScmProductListResponseVo::getMerchantId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        if (merchantIdSet.isEmpty()) {
            return;
        }
        Map<String, DataMerchantListOutputDto> merchantMap =
                dataMerchantClient.mapByIdSet(new IdSetRequest(merchantIdSet));
        if (CollectionUtil.isEmpty(merchantMap)) {
            return;
        }
        for (ScmProductListResponseVo record : records) {
            DataMerchantListOutputDto merchant = merchantMap.get(record.getMerchantId());
            if (null != merchant) {
                record.setMerchantName(merchant.getName());
            }
        }
    }

    private void fillUserName(List<ScmProductListResponseVo> records) {
        Set<String> userIdSet = new HashSet<>();
        for (ScmProductListResponseVo record : records) {
            if (StrUtil.isNotBlank(record.getCreateBy())) {
                userIdSet.add(record.getCreateBy());
            }
            if (StrUtil.isNotBlank(record.getUpdateBy())) {
                userIdSet.add(record.getUpdateBy());
            }
        }
        if (userIdSet.isEmpty()) {
            return;
        }
        Map<String, BIamUserDetailOutputDto> userMap = userClient.mapByIdSet(new IdSetRequest(userIdSet));
        if (null == userMap) {
            return;
        }
        for (ScmProductListResponseVo record : records) {
            record.setCreateName(getUserName(userMap, record.getCreateBy()));
            record.setUpdateName(getUserName(userMap, record.getUpdateBy()));
        }
    }

    private String getUserName(Map<String, BIamUserDetailOutputDto> userMap, String userId) {
        BIamUserDetailOutputDto user = userMap.get(userId);
        return null == user ? null : user.getName();
    }

    private void fillUserName(ScmProductDetailResponseVo responseVo) {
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
        responseVo.setCreateName(getUserName(userMap, responseVo.getCreateBy()));
        responseVo.setUpdateName(getUserName(userMap, responseVo.getUpdateBy()));
    }

    /**
     * 是否提交了媒体字段：未提交任何分组时不查询现有附件，避免无谓的远程调用
     */
    private boolean hasMediaField(ScmProductUpdateRequestVo request) {
        return null != request.getMainImageFileIdList()
                || null != request.getWhiteBackgroundImageFileIdList()
                || null != request.getLongImageFileIdList()
                || null != request.getScrollImageFileIdList()
                || null != request.getDetailImageFileIdList()
                || null != request.getMainVideoFileIdList()
                || null != request.getDetailVideoFileIdList()
                || null != request.getQualityReportFileIdList()
                || null != request.getCertificateFileIdList()
                || null != request.getBrandAuthorizationFileIdList()
                || null != request.getUserManualFileIdList();
    }

    /**
     * 新增：只处理携带文件的分组
     */
    private List<ScmMediaFileItemDto> buildCreateMediaList(ScmProductCreateRequestVo request) {
        List<ScmMediaFileItemDto> mediaList = new ArrayList<>();
        appendCreateMedia(mediaList, request.getMainImageFileIdList(), ScmProductAttachmentGroupEnum.MAIN_IMAGE);
        appendCreateMedia(mediaList, request.getWhiteBackgroundImageFileIdList(),
                ScmProductAttachmentGroupEnum.WHITE_BACKGROUND_IMAGE);
        appendCreateMedia(mediaList, request.getLongImageFileIdList(), ScmProductAttachmentGroupEnum.LONG_IMAGE);
        appendCreateMedia(mediaList, request.getScrollImageFileIdList(), ScmProductAttachmentGroupEnum.SCROLL_IMAGE);
        appendCreateMedia(mediaList, request.getDetailImageFileIdList(), ScmProductAttachmentGroupEnum.DETAIL_IMAGE);
        appendCreateMedia(mediaList, request.getMainVideoFileIdList(), ScmProductAttachmentGroupEnum.MAIN_VIDEO);
        appendCreateMedia(mediaList, request.getDetailVideoFileIdList(), ScmProductAttachmentGroupEnum.DETAIL_VIDEO);
        appendCreateMedia(mediaList, request.getQualityReportFileIdList(), ScmProductAttachmentGroupEnum.QUALITY_REPORT);
        appendCreateMedia(mediaList, request.getCertificateFileIdList(), ScmProductAttachmentGroupEnum.CERTIFICATE);
        appendCreateMedia(mediaList, request.getBrandAuthorizationFileIdList(),
                ScmProductAttachmentGroupEnum.BRAND_AUTHORIZATION);
        appendCreateMedia(mediaList, request.getUserManualFileIdList(), ScmProductAttachmentGroupEnum.USER_MANUAL);
        return mediaList;
    }

    private void appendCreateMedia(List<ScmMediaFileItemDto> mediaList,
                                   List<String> fileIdList,
                                   ScmProductAttachmentGroupEnum attachmentGroup) {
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
    private List<ScmMediaFileItemDto> buildUpdateMediaList(ScmProductUpdateRequestVo request,
                                                           Map<String, String> existingAttachmentMap) {
        List<ScmMediaFileItemDto> mediaList = new ArrayList<>();
        appendUpdateMedia(mediaList, request.getMainImageFileIdList(),
                ScmProductAttachmentGroupEnum.MAIN_IMAGE, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getWhiteBackgroundImageFileIdList(),
                ScmProductAttachmentGroupEnum.WHITE_BACKGROUND_IMAGE, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getLongImageFileIdList(),
                ScmProductAttachmentGroupEnum.LONG_IMAGE, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getScrollImageFileIdList(),
                ScmProductAttachmentGroupEnum.SCROLL_IMAGE, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getDetailImageFileIdList(),
                ScmProductAttachmentGroupEnum.DETAIL_IMAGE, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getMainVideoFileIdList(),
                ScmProductAttachmentGroupEnum.MAIN_VIDEO, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getDetailVideoFileIdList(),
                ScmProductAttachmentGroupEnum.DETAIL_VIDEO, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getQualityReportFileIdList(),
                ScmProductAttachmentGroupEnum.QUALITY_REPORT, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getCertificateFileIdList(),
                ScmProductAttachmentGroupEnum.CERTIFICATE, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getBrandAuthorizationFileIdList(),
                ScmProductAttachmentGroupEnum.BRAND_AUTHORIZATION, existingAttachmentMap);
        appendUpdateMedia(mediaList, request.getUserManualFileIdList(),
                ScmProductAttachmentGroupEnum.USER_MANUAL, existingAttachmentMap);
        return mediaList;
    }

    private void appendUpdateMedia(List<ScmMediaFileItemDto> mediaList,
                                   List<String> fileIdList,
                                   ScmProductAttachmentGroupEnum attachmentGroup,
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
     * 查询商品现有附件，得到「附件分组 -> 附件ID」映射，用于修改时沿用附件。
     */
    private Map<String, String> mapExistingAttachment(String productId) {
        ScmProductDetailOutputDto detail = productClient.getById(new IdRequest(productId));
        if (null == detail || CollectionUtil.isEmpty(detail.getMediaList())) {
            return Map.of();
        }
        return detail.getMediaList().stream()
                .filter(item -> StrUtil.isNotBlank(item.getAttachmentGroup()))
                .collect(Collectors.toMap(ScmMediaItemDto::getAttachmentGroup,
                        ScmMediaItemDto::getAttachmentId, (a, b) -> a));
    }

    private ScmProductUpdateSaleStatusInputDto buildSaleStatusInput(String id,
                                                                    ScmProductSaleStatusEnum saleStatus,
                                                                    String reason) {
        ScmProductUpdateSaleStatusInputDto inputDto = new ScmProductUpdateSaleStatusInputDto();
        inputDto.setId(id);
        inputDto.setSaleStatus(saleStatus);
        inputDto.setReason(reason);
        return inputDto;
    }
}
