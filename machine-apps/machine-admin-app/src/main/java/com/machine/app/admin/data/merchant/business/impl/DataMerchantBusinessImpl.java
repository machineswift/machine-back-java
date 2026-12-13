package com.machine.app.admin.data.merchant.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.admin.data.merchant.business.IDataMerchantBusiness;
import com.machine.app.admin.data.merchant.controller.vo.request.*;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantDetailResponseVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantExpandListResponseVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantSimpleListResponseVo;
import com.machine.client.data.filecenter.attachment.IDataAttachmentClient;
import com.machine.client.data.filecenter.attachment.IDataAttachmentVersionClient;
import com.machine.client.data.filecenter.attachment.dto.DataFileTempCreateDto;
import com.machine.client.data.filecenter.attachment.dto.input.DataAttachmentCreateInputDto;
import com.machine.client.data.filecenter.attachment.dto.input.DataAttachmentUkRequest;
import com.machine.client.data.filecenter.attachment.dto.input.DataAttachmentVersionUpdateInputDto;
import com.machine.client.data.merchant.IDataMerchantClient;
import com.machine.client.data.merchant.dto.input.*;
import com.machine.client.data.filecenter.attachment.IDataFileTempClient;
import com.machine.client.data.filecenter.attachment.dto.output.DataAttachmentDetailOutputDto;
import com.machine.client.data.filecenter.attachment.dto.output.DataFileTempDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantListOutputDto;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.sdk.base.envm.data.filecenter.DataFileTypeEnum;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.base.ModuleEnum;
import com.machine.sdk.base.envm.base.audit.OperateSourceEnum;
import com.machine.sdk.base.envm.data.filecenter.attachment.DataAttachmentOperationTypeEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantAttachmentGroupEnum;
import com.machine.sdk.base.exception.data.DataBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.starter.obs.operateLog.AttachmentOperationLogPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
public class DataMerchantBusinessImpl implements IDataMerchantBusiness {

    @Autowired
    private IDataMerchantClient merchantClient;

    @Autowired
    private IBIamUserClient userClient;

    @Autowired
    private IDataFileTempClient dataFileTempClient;

    @Autowired
    private IDataAttachmentClient dataAttachmentClient;

    @Autowired
    private IDataAttachmentVersionClient dataAttachmentVersionClient;

    @Autowired
    private AttachmentOperationLogPublisher attachmentOperationLogPublisher;

    @Override
    public String create(DataMerchantCreateRequestVo request) {
        validateFile(request.getLicenseFileId(), false, "营业执照");
        validateFile(request.getLogoFileId(), true, "LOGO");

        DataMerchantCreateInputDto inputDto = JSONUtil.toBean(JSONUtil.toJsonStr(request), DataMerchantCreateInputDto.class);
        // 文件ID先不落库，待附件创建后回写 attachmentId
        inputDto.setLicenseFileId(null);
        inputDto.setLogoFileId(null);
        String merchantId = merchantClient.create(inputDto);

        String licenseAttachmentId = createAttachment(merchantId, DataMerchantAttachmentGroupEnum.LICENSE.name(),
                request.getLicenseFileId(), "新增商家");
        String logoAttachmentId = createAttachment(merchantId, DataMerchantAttachmentGroupEnum.LOGO.name(),
                request.getLogoFileId(), "新增商家");
        if (StrUtil.isNotBlank(licenseAttachmentId) || StrUtil.isNotBlank(logoAttachmentId)) {
            DataMerchantUpdateFileInputDto fileInputDto = new DataMerchantUpdateFileInputDto();
            fileInputDto.setId(merchantId);
            fileInputDto.setLicenseAttachmentId(licenseAttachmentId);
            fileInputDto.setLogoAttachmentId(logoAttachmentId);
            merchantClient.updateFileId(fileInputDto);
        }
        return merchantId;
    }

    @Override
    public void update(DataMerchantUpdateRequestVo request) {
        DataMerchantDetailOutputDto current = merchantClient.detail(new IdRequest(request.getId()));
        if (null == current) {
            throw new DataBusinessException("data.merchant.business.update.notExists", "商家不存在");
        }
        boolean licenseChanged = StrUtil.isNotBlank(request.getLicenseFileId())
                && !StrUtil.equals(request.getLicenseFileId(), current.getLicenseAttachmentId());
        boolean logoChanged = StrUtil.isNotBlank(request.getLogoFileId())
                && !StrUtil.equals(request.getLogoFileId(), current.getLogoAttachmentId());
        if (licenseChanged) {
            validateFile(request.getLicenseFileId(), false, "营业执照");
        }
        if (logoChanged) {
            validateFile(request.getLogoFileId(), true, "LOGO");
        }

        DataMerchantUpdateInputDto inputDto = JSONUtil.toBean(JSONUtil.toJsonStr(request), DataMerchantUpdateInputDto.class);
        // 临时文件ID不落库，附件ID在保存后通过 updateFileId 回写
        inputDto.setLicenseFileId(null);
        inputDto.setLogoFileId(null);
        merchantClient.update(inputDto);

        if (!licenseChanged && !logoChanged) {
            return;
        }
        String newLicenseAttachmentId = licenseChanged
                ? saveAttachmentVersion(request.getId(), DataMerchantAttachmentGroupEnum.LICENSE.name(),
                current.getLicenseAttachmentId(), request.getLicenseFileId())
                : null;
        String newLogoAttachmentId = logoChanged
                ? saveAttachmentVersion(request.getId(), DataMerchantAttachmentGroupEnum.LOGO.name(),
                current.getLogoAttachmentId(), request.getLogoFileId())
                : null;
        if (StrUtil.isNotBlank(newLicenseAttachmentId) || StrUtil.isNotBlank(newLogoAttachmentId)) {
            DataMerchantUpdateFileInputDto fileInputDto = new DataMerchantUpdateFileInputDto();
            fileInputDto.setId(request.getId());
            fileInputDto.setLicenseAttachmentId(newLicenseAttachmentId);
            fileInputDto.setLogoAttachmentId(newLogoAttachmentId);
            merchantClient.updateFileId(fileInputDto);
        }
    }

    @Override
    public void updateStatus(DataMerchantUpdateStatusRequestVo request) {
        DataMerchantUpdateStatusInputDto inputDto = JSONUtil.toBean(JSONUtil.toJsonStr(request), DataMerchantUpdateStatusInputDto.class);
        merchantClient.updateStatus(inputDto);
    }

    @Override
    public DataMerchantDetailResponseVo detail(IdRequest request) {
        DataMerchantDetailOutputDto outputDto = merchantClient.detail(request);
        if (outputDto == null) {
            return null;
        }
        DataMerchantDetailResponseVo responseVo = JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), DataMerchantDetailResponseVo.class);
        fillUserNames(responseVo);
        return responseVo;
    }

    @Override
    public PageResponse<DataMerchantSimpleListResponseVo> pageSimple(DataMerchantQueryPageRequestVo request) {
        DataMerchantPageInputDto inputDto = JSONUtil.toBean(JSONUtil.toJsonStr(request), DataMerchantPageInputDto.class);
        PageResponse<DataMerchantListOutputDto> page = merchantClient.selectPage(inputDto);

        PageResponse<DataMerchantSimpleListResponseVo> pageResponse =
                new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return pageResponse;
        }
        pageResponse.setRecords(JSONUtil.toList(JSONUtil.toJsonStr(page.getRecords()), DataMerchantSimpleListResponseVo.class));
        return pageResponse;
    }

    @Override
    public PageResponse<DataMerchantExpandListResponseVo> pageExpand(DataMerchantQueryPageRequestVo request) {
        DataMerchantPageInputDto inputDto = JSONUtil.toBean(JSONUtil.toJsonStr(request), DataMerchantPageInputDto.class);
        PageResponse<DataMerchantListOutputDto> page = merchantClient.selectPage(inputDto);

        PageResponse<DataMerchantExpandListResponseVo> pageResponse =
                new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return pageResponse;
        }

        List<DataMerchantExpandListResponseVo> responseVoList =
                JSONUtil.toList(JSONUtil.toJsonStr(page.getRecords()), DataMerchantExpandListResponseVo.class);
        pageResponse.setRecords(responseVoList);
        fillUserNames(responseVoList);
        return pageResponse;
    }

    private void fillUserNames(DataMerchantDetailResponseVo responseVo) {
        Set<String> userIdSet = new HashSet<>();
        if (StrUtil.isNotBlank(responseVo.getCreateBy())) {
            userIdSet.add(responseVo.getCreateBy());
        }
        if (StrUtil.isNotBlank(responseVo.getUpdateBy())) {
            userIdSet.add(responseVo.getUpdateBy());
        }
        if (CollectionUtil.isEmpty(userIdSet)) {
            return;
        }
        Map<String, BIamUserDetailOutputDto> userMap = userClient.mapByIdSet(new IdSetRequest(userIdSet));
        if (StrUtil.isNotBlank(responseVo.getCreateBy()) && userMap.containsKey(responseVo.getCreateBy())) {
            responseVo.setCreateName(userMap.get(responseVo.getCreateBy()).getName());
        }
        if (StrUtil.isNotBlank(responseVo.getUpdateBy()) && userMap.containsKey(responseVo.getUpdateBy())) {
            responseVo.setUpdateName(userMap.get(responseVo.getUpdateBy()).getName());
        }
    }

    private void fillUserNames(List<DataMerchantExpandListResponseVo> list) {
        if (CollectionUtil.isEmpty(list)) {
            return;
        }
        Set<String> userIdSet = new HashSet<>();
        for (DataMerchantExpandListResponseVo vo : list) {
            if (StrUtil.isNotBlank(vo.getCreateBy())) {
                userIdSet.add(vo.getCreateBy());
            }
            if (StrUtil.isNotBlank(vo.getUpdateBy())) {
                userIdSet.add(vo.getUpdateBy());
            }
        }
        if (CollectionUtil.isEmpty(userIdSet)) {
            return;
        }
        Map<String, BIamUserDetailOutputDto> userMap = userClient.mapByIdSet(new IdSetRequest(userIdSet));
        for (DataMerchantExpandListResponseVo vo : list) {
            if (StrUtil.isNotBlank(vo.getCreateBy()) && userMap.containsKey(vo.getCreateBy())) {
                vo.setCreateName(userMap.get(vo.getCreateBy()).getName());
            }
            if (StrUtil.isNotBlank(vo.getUpdateBy()) && userMap.containsKey(vo.getUpdateBy())) {
                vo.setUpdateName(userMap.get(vo.getUpdateBy()).getName());
            }
        }
    }


    private void validateFile(String fileId, boolean imageOnly, String label) {
        if (StrUtil.isBlank(fileId)) {
            return;
        }
        DataFileTempDetailOutputDto fileTemp = dataFileTempClient.getById(new IdRequest(fileId));
        if (null == fileTemp) {
            throw new DataBusinessException("data.merchant.business.file.notExists", label + "文件不存在");
        }
        if (imageOnly && DataFileTypeEnum.IMAGE != fileTemp.getFileType()) {
            throw new DataBusinessException("data.merchant.business.file.wrongType", label + "必须是图片");
        }
        if (!imageOnly && DataFileTypeEnum.IMAGE != fileTemp.getFileType()
                && DataFileTypeEnum.DOCUMENT != fileTemp.getFileType()) {
            throw new DataBusinessException("data.merchant.business.file.wrongType", label + "必须为图片或文档");
        }
    }

    private String createAttachment(String merchantId,
                                    String attachmentGroup,
                                    String fileId,
                                    String changeDesc) {
        if (StrUtil.isBlank(fileId)) {
            return null;
        }
        DataAttachmentCreateInputDto inputDto = new DataAttachmentCreateInputDto();
        inputDto.setEntity(ModuleEntityEnum.DATA_MERCHANT);
        inputDto.setEntityId(merchantId);
        inputDto.setAttachmentGroup(attachmentGroup);
        inputDto.setExpireTime(Long.MAX_VALUE);
        inputDto.setChangeDesc(changeDesc);
        DataFileTempCreateDto fileTemp = new DataFileTempCreateDto();
        fileTemp.setFileId(fileId);
        inputDto.setFileTempList(List.of(fileTemp));
        String attachmentId = dataAttachmentClient.create(inputDto);
        attachmentOperationLogPublisher.publish(attachmentId, DataAttachmentOperationTypeEnum.UPLOAD,
                OperateSourceEnum.ADMIN_APP, ModuleEnum.DATA);
        return attachmentId;
    }

    private String saveAttachmentVersion(String merchantId,
                                         String attachmentGroup,
                                         String currentAttachmentId,
                                         String fileId) {
        if (StrUtil.isBlank(currentAttachmentId)) {
            // 商家表上的附件id可能缺失（历史数据），以唯一键为准：已存在则追加版本，不存在才新建
            DataAttachmentUkRequest ukRequest = new DataAttachmentUkRequest();
            ukRequest.setEntity(ModuleEntityEnum.DATA_MERCHANT);
            ukRequest.setEntityId(merchantId);
            ukRequest.setAttachmentGroup(attachmentGroup);
            DataAttachmentDetailOutputDto existAttachment = dataAttachmentClient.detailByUk(ukRequest);

            if (null == existAttachment) {
                return createAttachment(merchantId, attachmentGroup, fileId, "修改商家");
            }
            currentAttachmentId = existAttachment.getId();
        }

        DataAttachmentVersionUpdateInputDto inputDto = new DataAttachmentVersionUpdateInputDto();
        inputDto.setEntity(ModuleEntityEnum.DATA_MERCHANT);
        inputDto.setEntityId(merchantId);
        inputDto.setAttachmentGroup(attachmentGroup);
        inputDto.setChangeDesc("修改商家");
        DataFileTempCreateDto fileTemp = new DataFileTempCreateDto();
        fileTemp.setFileId(fileId);
        inputDto.setFileTempList(List.of(fileTemp));
        dataAttachmentVersionClient.update(inputDto);
        attachmentOperationLogPublisher.publish(currentAttachmentId, DataAttachmentOperationTypeEnum.UPDATE,
                OperateSourceEnum.ADMIN_APP, ModuleEnum.DATA);
        return currentAttachmentId;
    }
}
