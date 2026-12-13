package com.machine.app.iam.biam.download.business.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.iam.biam.download.business.IBIamDownloadBusiness;
import com.machine.app.iam.biam.download.controller.vo.request.BIamDownloadPageRequestVo;
import com.machine.app.iam.biam.download.controller.vo.response.BIamDownloadDetailResponseVo;
import com.machine.app.iam.biam.download.controller.vo.response.BIamDownloadListResponseVo;
import com.machine.client.data.filecenter.attachment.IDataAttachmentClient;
import com.machine.client.data.filecenter.attachment.dto.output.DataAttachmentWithCurrentFileInfoOutputDto;
import com.machine.client.data.filecenter.download.IDataDownloadClient;
import com.machine.client.data.filecenter.download.dto.input.DataDownloadQueryPageInputDto;
import com.machine.client.data.filecenter.download.dto.output.DataDownloadDetailOutputDto;
import com.machine.client.data.filecenter.download.dto.output.DataDownloadListOutputDto;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.sdk.base.envm.base.ModuleEnum;
import com.machine.sdk.base.envm.base.audit.OperateSourceEnum;
import com.machine.sdk.base.envm.data.filecenter.DataDownloadStatusEnum;
import com.machine.sdk.base.envm.data.filecenter.attachment.DataAttachmentOperationTypeEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.starter.obs.operateLog.AttachmentOperationLogPublisher;
import com.machine.starter.obs.service.ObsFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BIamDownloadBusinessImpl implements IBIamDownloadBusiness {

    @Autowired
    private IBIamUserClient userClient;

    @Autowired
    private IDataAttachmentClient dataAttachmentClient;

    @Autowired
    private IDataDownloadClient dataDownloadClient;

    @Autowired
    private AttachmentOperationLogPublisher attachmentOperationLogPublisher;

    @Autowired
    private ObsFileService obsFileService;

    @Override
    public void retry(IdRequest request) {
        dataDownloadClient.retry(request.getId());
    }

    @Override
    public BIamDownloadDetailResponseVo detail(IdRequest request) {
        DataDownloadDetailOutputDto outputDto = dataDownloadClient.getById(request);
        if (outputDto == null) {
            return null;
        }

        BIamDownloadDetailResponseVo responseVo = JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), BIamDownloadDetailResponseVo.class);
        if (StrUtil.isNotBlank(outputDto.getAttachmentId())) {
            DataAttachmentWithCurrentFileInfoOutputDto attachmentWithFileInfo = dataAttachmentClient.getCurrentByAttachmentId(new IdRequest(outputDto.getAttachmentId()));
            if (attachmentWithFileInfo != null) {
                List<DataAttachmentWithCurrentFileInfoOutputDto.DataFileInfo> fileInfoList = attachmentWithFileInfo.getFileInfoList();
                if (CollectionUtil.isNotEmpty(fileInfoList)) {
                    DataAttachmentWithCurrentFileInfoOutputDto.DataFileInfo dataFileInfo = fileInfoList.getFirst();

                    responseVo.setAttachmentId(outputDto.getAttachmentId());
                    responseVo.setFileType(dataFileInfo.getFileType());
                    responseVo.setAttachmentOriginalName(dataFileInfo.getOriginalName());
                    responseVo.setAttachmentSize(dataFileInfo.getSize());
                }
            }
        }
        return responseVo;
    }

    @Override
    public PageResponse<BIamDownloadListResponseVo> pageExpand(BIamDownloadPageRequestVo inputDto) {
        PageResponse<DataDownloadListOutputDto> page = dataDownloadClient.selectPage(
                BeanUtil.copyProperties(inputDto, DataDownloadQueryPageInputDto.class));

        PageResponse<BIamDownloadListResponseVo> pageResponse = new PageResponse<>(
                page.getCurrent(),
                page.getSize(),
                page.getTotal());
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return pageResponse;
        }

        // 查询附件数据
        Set<String> attachmentIdSet = page.getRecords().stream()
                .map(DataDownloadListOutputDto::getAttachmentId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        Map<String, DataAttachmentWithCurrentFileInfoOutputDto> attachmentWithFileInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(attachmentIdSet)) {
            attachmentWithFileInfoMap = dataAttachmentClient.mapCurrentByAttachmentIdSet(new IdSetRequest(attachmentIdSet));
        }

        List<BIamDownloadListResponseVo> responseVoList = new ArrayList<>();
        for (DataDownloadListOutputDto outputDto : page.getRecords()) {
            String attachmentId = outputDto.getAttachmentId();
            BIamDownloadListResponseVo responseVo = JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), BIamDownloadListResponseVo.class);

            if (StrUtil.isNotBlank(outputDto.getAttachmentId())) {
                DataAttachmentWithCurrentFileInfoOutputDto attachmentWithFileInfo = attachmentWithFileInfoMap.get(attachmentId);
                if (attachmentWithFileInfo != null) {
                    List<DataAttachmentWithCurrentFileInfoOutputDto.DataFileInfo> fileInfoList = attachmentWithFileInfo.getFileInfoList();
                    if (CollectionUtil.isNotEmpty(fileInfoList)) {
                        DataAttachmentWithCurrentFileInfoOutputDto.DataFileInfo dataFileInfo = fileInfoList.getFirst();
                        responseVo.setAttachmentId(attachmentId);
                        responseVo.setFileType(dataFileInfo.getFileType());
                        responseVo.setAttachmentOriginalName(dataFileInfo.getOriginalName());
                        responseVo.setAttachmentSize(dataFileInfo.getSize());
                    }

                    if (DataDownloadStatusEnum.FINISH == responseVo.getStatus()) {
                        responseVo.setExpireTime(attachmentWithFileInfo.getExpireTime());
                    }
                }
            }
            responseVoList.add(responseVo);
        }
        pageResponse.setRecords(responseVoList);

        {//创建人、修改人姓名
            Set<String> userIdSet = pageResponse.getRecords().stream().map(BIamDownloadListResponseVo::getCreateBy).collect(Collectors.toSet());
            userIdSet.addAll(pageResponse.getRecords().stream().map(BIamDownloadListResponseVo::getUpdateBy).collect(Collectors.toSet()));
            Map<String, BIamUserDetailOutputDto> userSimpleDetailMap = userClient.mapByIdSet(new IdSetRequest(userIdSet));
            for (BIamDownloadListResponseVo vo : pageResponse.getRecords()) {
                vo.setCreateName(userSimpleDetailMap.get(vo.getCreateBy()).getName());
                vo.setUpdateName(userSimpleDetailMap.get(vo.getUpdateBy()).getName());
            }
        }

        return pageResponse;
    }

    @Override
    public String url(String attachmentId) {
        if (StrUtil.isBlank(attachmentId)) {
            return null;
        }

        DataAttachmentWithCurrentFileInfoOutputDto attachmentWithFileInfo =
                dataAttachmentClient.getCurrentByAttachmentId(new IdRequest(attachmentId));
        if (null == attachmentWithFileInfo || CollectionUtil.isEmpty(attachmentWithFileInfo.getFileInfoList())) {
            return null;
        }

        String url = obsFileService.generatePresignedUrl(
                attachmentWithFileInfo.getFileInfoList().getFirst().getFileInfo(), true);
        if (StrUtil.isNotBlank(url)) {
            attachmentOperationLogPublisher.publish(attachmentId, DataAttachmentOperationTypeEnum.DOWNLOAD,
                    OperateSourceEnum.ADMIN_APP, ModuleEnum.DATA);
        }
        return url;
    }
}
