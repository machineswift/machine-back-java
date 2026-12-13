package com.machine.service.data.filecenter.attachment.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.machine.client.data.filecenter.attachment.dto.DataFileTempCreateDto;
import com.machine.client.data.filecenter.attachment.dto.input.DataAttachmentVersionCreateInputDto;
import com.machine.client.data.filecenter.attachment.dto.input.DataAttachmentVersionDeleteInputDto;
import com.machine.client.data.filecenter.attachment.dto.input.DataAttachmentVersionRollbackInputDto;
import com.machine.client.data.filecenter.attachment.dto.input.DataAttachmentVersionUpdateInputDto;
import com.machine.client.data.filecenter.attachment.dto.output.DataAttachmentVersionDetailOutputDto;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.data.filecenter.DataFileTypeEnum;
import com.machine.sdk.base.envm.data.filecenter.attachment.DataAttachmentChangeTypeEnum;
import com.machine.sdk.base.envm.data.filecenter.attachment.DataAttachmentStatusEnum;
import com.machine.sdk.base.exception.data.DataBusinessException;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.service.data.filecenter.attachment.dao.*;
import com.machine.service.data.filecenter.attachment.dao.mapper.entity.*;
import com.machine.service.data.filecenter.attachment.service.IDataAttachmentVersionService;
import com.machine.starter.obs.service.ObsFileService;
import com.machine.starter.obs.tool.ObsAttachmentPathBuilder;
import com.machine.starter.obs.validate.ModuleEntityValidatorRegistry;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DataAttachmentVersionServiceImpl implements IDataAttachmentVersionService {

    @Autowired
    private ObsFileService obsFileService;

    @Autowired
    private ModuleEntityValidatorRegistry moduleEntityValidatorRegistry;

    @Autowired
    private IDataFileDao fileDao;

    @Autowired
    private IDataFileTempDao dataFileTempDao;

    @Autowired
    private IDataAttachmentDao attachmentDao;

    @Autowired
    private IDataAttachmentVersionDao attachmentVersionDao;

    @Autowired
    private IDataAttachmentVersionFileDao attachmentVersionFileDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(DataAttachmentVersionCreateInputDto inputDto) {
        DataAttachmentEntity attachmentEntity = attachmentDao.getById(inputDto.getAttachmentId());
        if (attachmentEntity == null) {
            throw new DataBusinessException("data.attachmentVersion.service.create.attachmentNotExists", "附件不存在");
        }

        List<DataFileTempCreateDto> fileItemList = inputDto.getFileTempList();
        ResolvedFiles resolvedFiles = claimFiles(fileItemList);

        // 新增附件版本管理表数据
        DataAttachmentVersionEntity versionEntity = new DataAttachmentVersionEntity();
        versionEntity.setAttachmentId(attachmentEntity.getId());
        versionEntity.setStatus(DataAttachmentStatusEnum.ENABLED);
        versionEntity.setEntity(attachmentEntity.getEntity());
        versionEntity.setEntityId(attachmentEntity.getEntityId());
        versionEntity.setAttachmentGroup(attachmentEntity.getAttachmentGroup());
        versionEntity.setVersionNo(attachmentEntity.getMaxVersionNo());
        versionEntity.setIsCurrent(1);
        versionEntity.setChangeType(DataAttachmentChangeTypeEnum.CREATE);
        versionEntity.setChangeDesc(inputDto.getChangeDesc());
        versionEntity.setChangeTime(System.currentTimeMillis());
        String attachmentVersionId = attachmentVersionDao.insert(versionEntity);

        // 新增附件版本文件明细表数据
        ModuleEntityEnum entityEnum = versionEntity.getEntity();
        String entityId = versionEntity.getEntityId();
        String attachmentGroup = versionEntity.getAttachmentGroup();
        Integer versionNo = versionEntity.getVersionNo();

        // 临时文件需要构建上传路径
        String obsPath = resolvedFiles.tempFileMap().isEmpty()
                ? null
                : new ObsAttachmentPathBuilder().forAttachment(entityEnum, entityId, attachmentGroup, versionNo);

        for (DataFileTempCreateDto fileItem : fileItemList) {
            String fileId = resolveFileId(fileItem.getFileId(), resolvedFiles, obsPath);
            insertVersionFile(attachmentVersionId, fileId, fileItem.getSort(), fileItem.getFeatures());
        }

        return attachmentVersionId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(DataAttachmentVersionDeleteInputDto inputDto) {
        String attachmentId = inputDto.getAttachmentId();
        Integer targetVersionNo = inputDto.getTargetVersionNo();

        // 校验附件是否存在
        DataAttachmentEntity attachmentEntity = attachmentDao.getById(attachmentId);
        if (attachmentEntity == null) {
            throw new DataBusinessException("data.attachmentVersion.service.delete.attachmentNotExists", "附件不存在");
        }

        // 获取目标版本
        DataAttachmentVersionEntity targetVersionEntity = attachmentVersionDao.getTargetVersionNo(attachmentId, targetVersionNo);
        if (targetVersionEntity == null) {
            throw new DataBusinessException("data.attachmentVersion.service.delete.targetVersionNotExists", "目标版本不存在");
        }

        // 状态流转校验（ENABLED/LOCKED/DISABLED/EXPIRED → DELETED）
        if (!targetVersionEntity.getStatus().canTransitionTo(DataAttachmentStatusEnum.DELETED)) {
            throw new DataBusinessException("data.attachmentVersion.service.delete.statusNotAllowed", "当前状态不允许删除");
        }

        // 如果是当前版本，取消当前标记，并清空附件主表的当前版本ID
        if (targetVersionEntity.getIsCurrent() == 1) {
            targetVersionEntity.setIsCurrent(0);
            attachmentEntity.setCurrentVersionId(null);
            attachmentDao.update(attachmentEntity);
        }

        // 标记为已删除
        DataAttachmentVersionEntity updateVersionEntity = new DataAttachmentVersionEntity();
        updateVersionEntity.setId(targetVersionEntity.getId());
        updateVersionEntity.setStatus(DataAttachmentStatusEnum.DELETED);
        attachmentVersionDao.update(updateVersionEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(DataAttachmentVersionUpdateInputDto inputDto) {
        ModuleEntityEnum entityEnum = inputDto.getEntity();
        String entityId = inputDto.getEntityId();
        String attachmentGroup = inputDto.getAttachmentGroup();

        // 校验参数
        moduleEntityValidatorRegistry.validateAttachmentGroup(entityEnum, attachmentGroup);
        moduleEntityValidatorRegistry.validateEntityId(entityEnum, entityId);

        // 校验附件是否存在
        DataAttachmentEntity attachmentEntity = attachmentDao.getByUk(entityEnum, entityId, attachmentGroup);
        if (attachmentEntity == null) {
            throw new DataBusinessException("data.attachmentVersion.service.update.attachmentNotExists", "附件不存在");
        }

        List<DataFileTempCreateDto> fileItemList = inputDto.getFileTempList();
        ResolvedFiles resolvedFiles = claimFiles(fileItemList);

        // 获取当前生效版本，将其标记为历史版本
        DataAttachmentVersionEntity currentVersionEntity = attachmentVersionDao.getCurrentVersion(attachmentEntity.getId());
        if (currentVersionEntity != null) {
            currentVersionEntity.setIsCurrent(0);
            attachmentVersionDao.update(currentVersionEntity);
        }

        // 创建新版本
        int newVersionNo = attachmentEntity.getMaxVersionNo() + 1;
        DataAttachmentVersionEntity versionEntity = new DataAttachmentVersionEntity();
        versionEntity.setAttachmentId(attachmentEntity.getId());
        versionEntity.setStatus(DataAttachmentStatusEnum.ENABLED);
        versionEntity.setEntity(attachmentEntity.getEntity());
        versionEntity.setEntityId(attachmentEntity.getEntityId());
        versionEntity.setAttachmentGroup(attachmentEntity.getAttachmentGroup());
        versionEntity.setVersionNo(newVersionNo);
        versionEntity.setIsCurrent(1);
        versionEntity.setChangeType(DataAttachmentChangeTypeEnum.UPDATE);
        versionEntity.setChangeDesc(inputDto.getChangeDesc());
        versionEntity.setChangeTime(System.currentTimeMillis());
        String attachmentVersionId = attachmentVersionDao.insert(versionEntity);

        // 更新附件主表：当前版本ID和最大版本号
        DataAttachmentEntity updateAttachmentEntity = new DataAttachmentEntity();
        updateAttachmentEntity.setId(attachmentEntity.getId());
        updateAttachmentEntity.setCurrentVersionId(attachmentVersionId);
        updateAttachmentEntity.setMaxVersionNo(newVersionNo);
        attachmentDao.update(updateAttachmentEntity);

        // 上传文件并创建版本文件明细（仅存在临时文件时才需要构建上传路径）
        String obsPath = resolvedFiles.tempFileMap().isEmpty()
                ? null
                : new ObsAttachmentPathBuilder().forAttachment(entityEnum, entityId, attachmentGroup, newVersionNo);

        for (DataFileTempCreateDto fileItem : fileItemList) {
            String fileId = resolveFileId(fileItem.getFileId(), resolvedFiles, obsPath);
            insertVersionFile(attachmentVersionId, fileId, fileItem.getSort(), fileItem.getFeatures());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollback(DataAttachmentVersionRollbackInputDto inputDto) {
        String attachmentId = inputDto.getAttachmentId();
        Integer targetVersionNo = inputDto.getTargetVersionNo();

        // 校验附件是否存在
        DataAttachmentEntity attachmentEntity = attachmentDao.getById(attachmentId);
        if (attachmentEntity == null) {
            throw new DataBusinessException("data.attachmentVersion.service.rollback.attachmentNotExists", "附件不存在");
        }

        // 校验版本号合法性，不能回滚到当前版本或更高版本
        if (targetVersionNo >= attachmentEntity.getMaxVersionNo()) {
            throw new DataBusinessException("data.attachmentVersion.service.rollback.invalidVersionNo", "只能回滚到历史版本");
        }

        // 获取目标版本（被回滚的目标）
        DataAttachmentVersionEntity targetVersionEntity = attachmentVersionDao.getTargetVersionNo(attachmentId, targetVersionNo);
        if (null == targetVersionEntity) {
            throw new DataBusinessException("data.attachmentVersion.service.rollback.targetVersionNotExists", "目标版本不存在");
        }

        // 获取当前版本，标记为历史
        DataAttachmentVersionEntity currentVersionEntity = attachmentVersionDao.getCurrentVersion(attachmentId);
        if (currentVersionEntity != null) {
            currentVersionEntity.setIsCurrent(0);
            attachmentVersionDao.update(currentVersionEntity);
        }

        // 创建新版本（回滚版本）
        int newVersionNo = attachmentEntity.getMaxVersionNo() + 1;
        DataAttachmentVersionEntity versionEntity = new DataAttachmentVersionEntity();
        versionEntity.setAttachmentId(attachmentEntity.getId());
        versionEntity.setStatus(DataAttachmentStatusEnum.ENABLED);
        versionEntity.setEntity(attachmentEntity.getEntity());
        versionEntity.setEntityId(attachmentEntity.getEntityId());
        versionEntity.setAttachmentGroup(attachmentEntity.getAttachmentGroup());
        versionEntity.setVersionNo(newVersionNo);
        versionEntity.setIsCurrent(1);
        versionEntity.setSourceVersionId(targetVersionEntity.getId());
        versionEntity.setChangeType(DataAttachmentChangeTypeEnum.ROLLBACK);
        versionEntity.setChangeDesc("回滚到版本 " + targetVersionNo);
        versionEntity.setChangeTime(System.currentTimeMillis());
        String attachmentVersionId = attachmentVersionDao.insert(versionEntity);

        // 更新附件主表：当前版本ID和最大版本号
        DataAttachmentEntity updateAttachmentEntity = new DataAttachmentEntity();
        updateAttachmentEntity.setId(attachmentId);
        updateAttachmentEntity.setCurrentVersionId(attachmentVersionId);
        updateAttachmentEntity.setMaxVersionNo(newVersionNo);
        attachmentDao.update(updateAttachmentEntity);

        // 获取目标版本的文件列表，复制到新版本（复用已有文件，无需重新上传）
        List<DataAttachmentVersionFileEntity> targetVersionFiles = attachmentVersionFileDao.listByVersionId(targetVersionEntity.getId());
        for (DataAttachmentVersionFileEntity targetVersionFile : targetVersionFiles) {
            DataAttachmentVersionFileEntity versionFileEntity = new DataAttachmentVersionFileEntity();
            versionFileEntity.setAttachmentVersionId(attachmentVersionId);
            versionFileEntity.setFileId(targetVersionFile.getFileId());
            versionFileEntity.setSort(targetVersionFile.getSort());
            versionFileEntity.setFeatures(targetVersionFile.getFeatures());
            attachmentVersionFileDao.insert(versionFileEntity);
        }
    }

    @Override
    public DataAttachmentVersionDetailOutputDto getById(String id) {
        DataAttachmentVersionEntity versionEntity = attachmentVersionDao.getById(id);
        if (versionEntity == null) {
            return null;
        }

        return JSONUtil.toBean(JSONUtil.toJsonStr(versionEntity), DataAttachmentVersionDetailOutputDto.class);
    }

    @Override
    public List<DataAttachmentVersionDetailOutputDto> listByAttachmentId(String attachmentId) {
        List<DataAttachmentVersionEntity> versionEntityList = attachmentVersionDao.listByAttachmentId(attachmentId);
        if (CollectionUtil.isEmpty(versionEntityList)) {
            return List.of();
        }

        return JSONUtil.toList(JSONUtil.toJsonStr(versionEntityList), DataAttachmentVersionDetailOutputDto.class);
    }

    @Override
    public List<DataAttachmentVersionDetailOutputDto> listByIdSet(IdSetRequest request) {
        List<DataAttachmentVersionEntity> versionEntityList = attachmentVersionDao.selectByIds(request.getIdSet());
        if (CollectionUtil.isEmpty(versionEntityList)) {
            return List.of();
        }

        return JSONUtil.toList(JSONUtil.toJsonStr(versionEntityList), DataAttachmentVersionDetailOutputDto.class);
    }

    /**
     * 解析并抢占提交的文件ID。
     * <p>
     * 文件ID可能是临时文件（已上传但未关联业务），也可能是已持久化的文件（如素材中心文件）。
     * 临时文件在解析阶段即删除记录完成消费，并发重复提交时只有一个请求能抢占成功；
     * 对应的 OBS 对象延迟到事务提交后再删除，事务回滚时临时记录随回滚恢复、对象不会丢。
     */
    private ResolvedFiles claimFiles(List<DataFileTempCreateDto> fileItemList) {
        if (CollectionUtil.isEmpty(fileItemList)) {
            throw new DataBusinessException("data.attachmentVersion.service.fileListEmpty", "文件列表不能为空");
        }

        List<String> fileIdList = fileItemList.stream()
                .map(DataFileTempCreateDto::getFileId)
                .toList();
        Set<String> fileIdSet = new HashSet<>(fileIdList);
        if (fileIdSet.size() != fileIdList.size()) {
            throw new DataBusinessException("data.attachmentVersion.service.fileIdDuplicated", "文件ID不能重复");
        }

        // 先查临时文件表，未命中的再查文件主表
        Map<String, DataFileTempEntity> tempFileMap = new HashMap<>();
        for (DataFileTempEntity fileTempEntity : dataFileTempDao.selectByIds(fileIdSet)) {
            if (dataFileTempDao.deleteById(fileTempEntity.getId()) == 0) {
                throw new DataBusinessException("data.attachmentVersion.service.fileConsumed", "文件已被使用，请重新上传");
            }
            tempFileMap.put(fileTempEntity.getId(), fileTempEntity);
            deleteObsFileAfterCommit(JSONUtil.toBean(fileTempEntity.getFileInfo(), FileInfo.class));
        }

        Set<String> existFileIdSet = fileIdSet.stream()
                .filter(fileId -> !tempFileMap.containsKey(fileId))
                .collect(Collectors.toSet());

        Map<String, DataFileEntity> existFileMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(existFileIdSet)) {
            List<DataFileEntity> existFileList = fileDao.selectByIdSet(existFileIdSet);
            if (existFileIdSet.size() != existFileList.size()) {
                Set<String> missingFileIdSet = new HashSet<>(existFileIdSet);
                existFileList.forEach(fileEntity -> missingFileIdSet.remove(fileEntity.getId()));
                log.warn("附件版本关联的文件不存在或已过期，fileIdSet={}", missingFileIdSet);
                throw new DataBusinessException("data.attachmentVersion.service.fileNotExists", "文件不存在或已过期，请重新上传");
            }
            existFileMap.putAll(existFileList.stream()
                    .collect(Collectors.toMap(DataFileEntity::getId, Function.identity())));
        }

        return new ResolvedFiles(tempFileMap, existFileMap);
    }

    /**
     * 临时文件转存为持久化文件；已持久化的文件直接关联，不做复制
     */
    private String resolveFileId(String fileId,
                                 ResolvedFiles resolvedFiles,
                                 String obsPath) {
        DataFileTempEntity fileTempEntity = resolvedFiles.tempFileMap().get(fileId);
        if (fileTempEntity != null) {
            return copyTempFileToPermanent(fileTempEntity, obsPath);
        }
        return resolvedFiles.existFileMap().get(fileId).getId();
    }

    /**
     * 将临时文件转存到永久存储，并新增文件主表记录
     */
    private String copyTempFileToPermanent(DataFileTempEntity fileTempEntity,
                                           String obsPath) {
        DataFileTypeEnum fileType = fileTempEntity.getFileType();
        FileInfo fileTempInfo = JSONUtil.toBean(fileTempEntity.getFileInfo(), FileInfo.class);

        // 上传文件（需要 SHA-256 哈希）
        FileInfo fileInfo;
        if (DataFileTypeEnum.IMAGE == fileType) {
            fileInfo = obsFileService.uploadImageWithHash(obsFileService.downloadToStream(fileTempInfo), fileTempEntity.getOriginalName(), obsPath);
        } else {
            fileInfo = obsFileService.uploadWithHash(obsFileService.downloadToStream(fileTempInfo), fileTempEntity.getOriginalName(), obsPath);
        }

        DataFileEntity fileEntity = new DataFileEntity();
        fileEntity.setFileType(fileType);
        fileEntity.setOriginalName(fileTempEntity.getOriginalName());
        fileEntity.setStorageName(fileInfo.getFilename());
        fileEntity.setStoragePath(fileInfo.getPath());
        fileEntity.setHashSha256(fileInfo.getHashInfo() != null ? fileInfo.getHashInfo().getSha256() : null);
        fileInfo.setHashInfo(null);
        fileEntity.setFileInfo(JSONUtil.toJsonStr(fileInfo));
        fileEntity.setSize(fileInfo.getSize());
        return fileDao.insert(fileEntity);
    }

    private void insertVersionFile(String attachmentVersionId,
                                   String fileId,
                                   Long sort,
                                   String features) {
        DataAttachmentVersionFileEntity versionFileEntity = new DataAttachmentVersionFileEntity();
        versionFileEntity.setAttachmentVersionId(attachmentVersionId);
        versionFileEntity.setFileId(fileId);
        versionFileEntity.setSort(sort);
        versionFileEntity.setFeatures(features);
        attachmentVersionFileDao.insert(versionFileEntity);
    }

    /**
     * 事务提交后再删除临时文件的 OBS 对象，避免事务回滚但对象已被删除
     */
    private void deleteObsFileAfterCommit(FileInfo fileTempInfo) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            deleteObsFileQuietly(fileTempInfo);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                deleteObsFileQuietly(fileTempInfo);
            }
        });
    }

    /**
     * 临时记录已删除，OBS 删除失败不再影响主流程，留给兜底清理
     */
    private void deleteObsFileQuietly(FileInfo fileTempInfo) {
        try {
            obsFileService.delete(fileTempInfo);
        } catch (Exception exception) {
            log.error("临时文件对象删除失败，等待兜底清理，fileInfo={}", JSONUtil.toJsonStr(fileTempInfo), exception);
        }
    }

    private record ResolvedFiles(Map<String, DataFileTempEntity> tempFileMap,
                                 Map<String, DataFileEntity> existFileMap) {
    }

}
