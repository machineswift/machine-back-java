package com.machine.service.scm.product.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.data.filecenter.attachment.IDataAttachmentClient;
import com.machine.client.data.filecenter.attachment.IDataAttachmentVersionClient;
import com.machine.client.data.filecenter.attachment.dto.DataFileTempCreateDto;
import com.machine.client.data.filecenter.attachment.dto.input.DataAttachmentCreateInputDto;
import com.machine.client.data.filecenter.attachment.dto.input.DataAttachmentUkRequest;
import com.machine.client.data.filecenter.attachment.dto.input.DataAttachmentVersionUpdateInputDto;
import com.machine.client.data.filecenter.attachment.dto.output.DataAttachmentDetailOutputDto;
import com.machine.client.data.leaf.IDataLeaf4ScmCodeClient;
import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
import com.machine.client.scm.product.dto.ScmMediaFileItemDto;
import com.machine.client.scm.product.dto.ScmMediaItemDto;
import com.machine.client.scm.product.dto.input.ScmSpuAuditInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuChangeIdentityInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuCreateInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuQueryPageInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuUpdateInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuUpdateStatusInputDto;
import com.machine.client.scm.product.dto.output.ScmSpuDetailOutputDto;
import com.machine.client.scm.product.dto.output.ScmSpuListOutputDto;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.base.ModuleEnum;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.base.audit.OperateSourceEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.envm.data.filecenter.attachment.DataAttachmentOperationTypeEnum;
import com.machine.sdk.base.envm.scm.category.ScmAttributeTypeEnum;
import com.machine.sdk.base.envm.scm.product.ScmSpuAttachmentGroupEnum;
import com.machine.sdk.base.exception.scm.ScmBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.scm.attribute.dao.IScmAttributeDao;
import com.machine.service.scm.attribute.dao.IScmAttributeValueDao;
import com.machine.service.scm.attribute.dao.IScmBackCategoryAttributeRelationDao;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmAttributeEntity;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmAttributeValueEntity;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmBackCategoryAttributeRelationEntity;
import com.machine.service.scm.brand.dao.IScmBackCategoryBrandRelationDao;
import com.machine.service.scm.brand.dao.IScmBrandConfigDao;
import com.machine.service.scm.brand.dao.entity.ScmBackCategoryBrandRelationEntity;
import com.machine.service.scm.category.dao.IScmBackCategoryDao;
import com.machine.service.scm.category.dao.mapper.entity.ScmBackCategoryEntity;
import com.machine.service.scm.product.dao.IScmProductDao;
import com.machine.service.scm.product.dao.IScmSpuAttributeValueDao;
import com.machine.service.scm.product.dao.IScmSpuDao;
import com.machine.service.scm.product.dao.IScmSpuMediaDao;
import com.machine.service.scm.product.dao.mapper.entity.ScmSpuAttributeValueEntity;
import com.machine.service.scm.product.dao.mapper.entity.ScmSpuEntity;
import com.machine.service.scm.product.dao.mapper.entity.ScmSpuMediaEntity;
import com.machine.service.scm.product.service.IScmSpuService;
import com.machine.service.scm.series.dao.IScmSeriesDao;
import com.machine.service.scm.series.dao.entity.ScmSeriesEntity;
import com.machine.starter.obs.operateLog.AttachmentOperationLogPublisher;
import com.machine.starter.obs.tool.AttachmentExpireTimeUtil;
import com.machine.starter.redis.cache.scm.RedisScmBackCategoryCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ScmSpuServiceImpl implements IScmSpuService {

    @Autowired
    private IScmSpuDao spuDao;

    @Autowired
    private IScmSpuAttributeValueDao spuAttributeValueDao;

    @Autowired
    private IScmSpuMediaDao spuMediaDao;

    @Autowired
    private IScmProductDao productDao;

    @Autowired
    private IScmAttributeDao attributeDao;

    @Autowired
    private IScmAttributeValueDao attributeValueDao;

    @Autowired
    private IScmBackCategoryAttributeRelationDao backCategoryAttributeRelationDao;

    @Autowired
    private IScmBackCategoryDao backCategoryDao;

    @Autowired
    private IScmBrandConfigDao brandConfigDao;

    @Autowired
    private IScmBackCategoryBrandRelationDao backCategoryBrandRelationDao;

    @Autowired
    private IScmSeriesDao seriesDao;

    @Autowired
    private RedisScmBackCategoryCache cacheScmBackCategory;

    @Autowired
    private IDataLeaf4ScmCodeClient leaf4ScmCodeClient;

    @Autowired
    private IDataAttachmentClient attachmentClient;

    @Autowired
    private IDataAttachmentVersionClient attachmentVersionClient;

    @Autowired
    private AttachmentOperationLogPublisher attachmentOperationLogPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(ScmSpuCreateInputDto inputDto) {
        validateCategoryAndBrand(inputDto.getCategoryId(), inputDto.getBrandId());
        if (StrUtil.isNotBlank(inputDto.getSeriesId())) {
            validateSeries(inputDto.getBrandId(), inputDto.getSeriesId());
        }
        if (null != spuDao.getByBrandIdAndName(inputDto.getBrandId(), inputDto.getName())) {
            throw new ScmBusinessException("scm.spu.create.nameExists", "该品牌下SPU名称已存在");
        }
        validateAttributeValueList(inputDto.getCategoryId(), inputDto.getAttributeValueList());
        validateMediaList(inputDto.getMediaList(), Map.of(), true);

        ScmSpuEntity entity = new ScmSpuEntity();
        entity.setCategoryId(inputDto.getCategoryId());
        entity.setBrandId(inputDto.getBrandId());
        entity.setSeriesId(StrUtil.isBlank(inputDto.getSeriesId()) ? null : inputDto.getSeriesId());
        // 编码由数据服务统一生成
        entity.setCode(leaf4ScmCodeClient.spuCode());
        entity.setName(inputDto.getName());
        // 状态由列表开关单独维护，新增时默认禁用
        entity.setStatus(StatusEnum.DISABLE);
        // 审核状态由提交流程驱动，创建时为未提交审核
        entity.setAuditStatus(PceAuditStatusEnum.NOT_SUBMITTED);
        entity.setSort(null == inputDto.getSort() ? 0L : inputDto.getSort());
        entity.setFeatures(inputDto.getFeatures());

        String spuId = spuDao.insert(entity);
        saveAttributeValueList(spuId, inputDto.getAttributeValueList());
        saveMediaList(spuId, inputDto.getMediaList());
        return spuId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(IdRequest request) {
        ScmSpuEntity entity = spuDao.getById(request.getId());
        if (null == entity) {
            return;
        }
        validateNotAuditing(entity, "删除");
        if (productDao.countBySpuId(entity.getId()) > 0) {
            throw new ScmBusinessException("scm.spu.delete.boundProduct", "SPU已绑定商品，不能删除");
        }
        spuAttributeValueDao.deleteBySpuId(entity.getId());
        spuMediaDao.deleteBySpuId(entity.getId());
        spuDao.deleteById(entity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ScmSpuUpdateInputDto inputDto) {
        ScmSpuEntity oldEntity = spuDao.getById(inputDto.getId());
        if (null == oldEntity) {
            throw new ScmBusinessException("scm.spu.update.notExists", "SPU不存在");
        }
        validateNotAuditing(oldEntity, "修改");

        // 类目、品牌、编码、关键属性属于身份信息，通过「变更身份信息」接口维护
        ScmSpuEntity entityByName = spuDao.getByBrandIdAndName(oldEntity.getBrandId(), inputDto.getName());
        if (null != entityByName && !entityByName.getId().equals(oldEntity.getId())) {
            throw new ScmBusinessException("scm.spu.update.nameExists", "该品牌下SPU名称已存在");
        }
        List<ScmSpuMediaEntity> oldMediaList = spuMediaDao.listBySpuId(oldEntity.getId());
        Map<String, ScmSpuMediaEntity> oldMediaMap = oldMediaList.stream()
                .collect(Collectors.toMap(ScmSpuMediaEntity::getAttachmentGroup, item -> item, (a, b) -> a));
        validateMediaList(inputDto.getMediaList(), oldMediaMap, false);

        ScmSpuEntity entity = new ScmSpuEntity();
        entity.setId(oldEntity.getId());
        entity.setName(inputDto.getName());
        entity.setSort(inputDto.getSort());
        entity.setFeatures(inputDto.getFeatures());
        // 系列：null 不修改；空字符串清空（写入空串，与存量数据保持一致）；变更时才校验
        if (inputDto.getSeriesId() != null) {
            if (StrUtil.isBlank(inputDto.getSeriesId())) {
                entity.setSeriesId("");
            } else if (!inputDto.getSeriesId().equals(oldEntity.getSeriesId())) {
                validateSeries(oldEntity.getBrandId(), inputDto.getSeriesId());
                entity.setSeriesId(inputDto.getSeriesId());
            }
        }
        spuDao.update(entity);

        // 媒体为增量语义：不传分组不改动，空集合清空，非空集合以传入的完整文件ID为准
        if (null != inputDto.getMediaList()) {
            applyMediaList(oldEntity.getId(), inputDto.getMediaList());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(ScmSpuUpdateStatusInputDto inputDto) {
        ScmSpuEntity oldEntity = spuDao.getById(inputDto.getId());
        if (null == oldEntity) {
            throw new ScmBusinessException("scm.spu.update.notExists", "SPU不存在");
        }
        validateNotAuditing(oldEntity, "修改状态");
        if (inputDto.getStatus() == oldEntity.getStatus()) {
            return;
        }

        ScmSpuEntity entity = new ScmSpuEntity();
        entity.setId(oldEntity.getId());
        entity.setStatus(inputDto.getStatus());
        spuDao.update(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeIdentity(ScmSpuChangeIdentityInputDto inputDto) {
        ScmSpuEntity oldEntity = spuDao.getById(inputDto.getId());
        if (null == oldEntity) {
            throw new ScmBusinessException("scm.spu.update.notExists", "SPU不存在");
        }
        if (!isIdentityEditable(oldEntity)) {
            throw new ScmBusinessException("scm.spu.changeIdentity.auditLocked", "SPU审核中或已通过审核，不允许变更身份信息");
        }
        validateCategoryAndBrand(inputDto.getCategoryId(), inputDto.getBrandId());

        if (!oldEntity.getCode().equals(inputDto.getCode())) {
            ScmSpuEntity entityByCode = spuDao.getByCode(inputDto.getCode());
            if (null != entityByCode && !entityByCode.getId().equals(oldEntity.getId())) {
                throw new ScmBusinessException("scm.spu.update.codeExists", "SPU编码已存在");
            }
        }
        // 品牌变更后，同一品牌下名称仍需唯一
        ScmSpuEntity entityByName = spuDao.getByBrandIdAndName(inputDto.getBrandId(), oldEntity.getName());
        if (null != entityByName && !entityByName.getId().equals(oldEntity.getId())) {
            throw new ScmBusinessException("scm.spu.update.nameExists", "该品牌下SPU名称已存在");
        }
        validateAttributeValueList(inputDto.getCategoryId(), inputDto.getAttributeValueList());

        ScmSpuEntity entity = new ScmSpuEntity();
        entity.setId(oldEntity.getId());
        entity.setCategoryId(inputDto.getCategoryId());
        entity.setBrandId(inputDto.getBrandId());
        entity.setCode(inputDto.getCode());
        // 系列：传空解除关联；非空需属于新品牌且启用；未传但品牌已变更时原系列不再适用，一并解除
        if (null != inputDto.getSeriesId()) {
            if (StrUtil.isBlank(inputDto.getSeriesId())) {
                entity.setSeriesId("");
            } else {
                validateSeries(inputDto.getBrandId(), inputDto.getSeriesId());
                entity.setSeriesId(inputDto.getSeriesId());
            }
        } else if (!oldEntity.getBrandId().equals(inputDto.getBrandId())) {
            entity.setSeriesId("");
        }
        spuDao.update(entity);

        spuAttributeValueDao.deleteBySpuId(oldEntity.getId());
        saveAttributeValueList(oldEntity.getId(), inputDto.getAttributeValueList());
    }

    @Override
    public void submitAudit(IdRequest request) {
        ScmSpuEntity entity = getEntityOrThrow(request.getId());
        if (!isIdentityEditable(entity)) {
            throw new ScmBusinessException("scm.spu.submitAudit.statusInvalid", "当前审核状态不允许提交审核");
        }
        // TODO 接入流程引擎后：在此启动审核流程，并记录流程实例ID
        updateAuditStatus(entity.getId(), PceAuditStatusEnum.PENDING);
    }

    @Override
    public void withdrawAudit(IdRequest request) {
        ScmSpuEntity entity = getEntityOrThrow(request.getId());
        if (PceAuditStatusEnum.PENDING != entity.getAuditStatus()) {
            throw new ScmBusinessException("scm.spu.withdrawAudit.statusInvalid", "只有待审核状态可以撤回");
        }
        // TODO 接入流程引擎后：在此取消审核流程实例
        updateAuditStatus(entity.getId(), PceAuditStatusEnum.CANCELLED);
    }

    @Override
    public void audit(ScmSpuAuditInputDto inputDto) {
        ScmSpuEntity entity = getEntityOrThrow(inputDto.getId());
        if (PceAuditStatusEnum.PENDING != entity.getAuditStatus()) {
            throw new ScmBusinessException("scm.spu.audit.statusInvalid", "只有待审核状态可以审核");
        }
        PceAuditStatusEnum targetStatus = Boolean.TRUE.equals(inputDto.getApproved())
                ? PceAuditStatusEnum.APPROVED : PceAuditStatusEnum.REJECTED;
        updateAuditStatus(entity.getId(), targetStatus);
    }

    /**
     * 身份信息（类目/品牌/编码/关键属性）仅在未进入审核流程时可变更
     */
    private boolean isIdentityEditable(ScmSpuEntity entity) {
        PceAuditStatusEnum auditStatus = entity.getAuditStatus();
        return null == auditStatus
                || PceAuditStatusEnum.NOT_SUBMITTED == auditStatus
                || PceAuditStatusEnum.REJECTED == auditStatus
                || PceAuditStatusEnum.CANCELLED == auditStatus;
    }

    private void validateNotAuditing(ScmSpuEntity entity, String action) {
        if (PceAuditStatusEnum.PENDING == entity.getAuditStatus()) {
            throw new ScmBusinessException("scm.spu.validate.auditing", "SPU审核中，不允许" + action);
        }
    }

    private ScmSpuEntity getEntityOrThrow(String id) {
        ScmSpuEntity entity = spuDao.getById(id);
        if (null == entity) {
            throw new ScmBusinessException("scm.spu.update.notExists", "SPU不存在");
        }
        return entity;
    }

    private void updateAuditStatus(String id, PceAuditStatusEnum auditStatus) {
        ScmSpuEntity entity = new ScmSpuEntity();
        entity.setId(id);
        entity.setAuditStatus(auditStatus);
        spuDao.update(entity);
    }

    @Override
    public ScmSpuDetailOutputDto getById(IdRequest request) {
        ScmSpuEntity entity = spuDao.getById(request.getId());
        if (null == entity) {
            return null;
        }
        ScmSpuDetailOutputDto outputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmSpuDetailOutputDto.class);
        outputDto.setAttributeValueList(listAttributeValue(entity.getId()));
        outputDto.setMediaList(listMedia(entity.getId()));
        return outputDto;
    }

    @Override
    public List<ScmSpuListOutputDto> listByIdSet(IdSetRequest request) {
        if (null == request || CollectionUtil.isEmpty(request.getIdSet())) {
            return List.of();
        }
        List<ScmSpuEntity> entityList = spuDao.listByIdSet(request.getIdSet());
        if (CollectionUtil.isEmpty(entityList)) {
            return List.of();
        }
        return entityList.stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmSpuListOutputDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public PageResponse<ScmSpuListOutputDto> selectPage(ScmSpuQueryPageInputDto inputDto) {
        Set<String> categoryIdIn = null;
        if (CollectionUtil.isNotEmpty(inputDto.getCategoryIdSet())) {
            categoryIdIn = cacheScmBackCategory.recursionSubIdSet(inputDto.getCategoryIdSet());
            if (categoryIdIn.isEmpty()) {
                return new PageResponse<>(inputDto.getCurrent(), inputDto.getSize(), 0L);
            }
        }

        IPage<ScmSpuEntity> page = spuDao.selectPage(inputDto, categoryIdIn);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<ScmSpuListOutputDto> records = page.getRecords().stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmSpuListOutputDto.class))
                .collect(Collectors.toList());
        return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    private void validateCategoryAndBrand(String categoryId, String brandId) {
        if (null == backCategoryDao.getById(categoryId)) {
            throw new ScmBusinessException("scm.spu.validate.categoryNotExists", "类目不存在");
        }
        if (null == brandConfigDao.getByBrandId(brandId)) {
            throw new ScmBusinessException("scm.spu.validate.brandNotExists", "品牌不存在");
        }
        List<ScmBackCategoryBrandRelationEntity> relationList =
                backCategoryBrandRelationDao.listByBrandId(brandId);
        boolean bound = relationList.stream()
                .anyMatch(item -> categoryId.equals(item.getBackCategoryId()));
        if (!bound) {
            throw new ScmBusinessException("scm.spu.validate.brandCategoryNotBound", "品牌未绑定该类目");
        }
    }

    private void validateSeries(String brandId, String seriesId) {
        ScmSeriesEntity series = seriesDao.getById(seriesId);
        if (series == null) {
            throw new ScmBusinessException("scm.spu.validate.seriesNotExists", "商品系列不存在");
        }
        if (!brandId.equals(series.getBrandId())) {
            throw new ScmBusinessException("scm.spu.validate.seriesBrandMismatch", "商品系列不属于该品牌");
        }
        if (StatusEnum.DISABLE.equals(series.getStatus())) {
            throw new ScmBusinessException("scm.spu.validate.seriesDisabled", "商品系列已禁用");
        }
    }

    private void validateAttributeValueList(String categoryId, List<ScmAttributeValueItemDto> attributeValueList) {
        if (CollectionUtil.isEmpty(attributeValueList)) {
            throw new ScmBusinessException("scm.spu.validate.attributeValueEmpty", "关键属性值不能为空");
        }
        Set<String> attributeIdSet = attributeValueList.stream()
                .map(ScmAttributeValueItemDto::getAttributeId)
                .collect(Collectors.toSet());
        if (attributeIdSet.size() != attributeValueList.size()) {
            throw new ScmBusinessException("scm.spu.validate.attributeRepeat", "同一属性不能重复录入");
        }

        List<ScmAttributeEntity> attributeList = attributeDao.listByIdSet(attributeIdSet);
        if (CollectionUtil.isEmpty(attributeList) || attributeList.size() != attributeIdSet.size()) {
            throw new ScmBusinessException("scm.spu.validate.attributeNotExists", "关键属性不存在");
        }
        for (ScmAttributeEntity attribute : attributeList) {
            if (ScmAttributeTypeEnum.KEY != attribute.getAttributeType()) {
                throw new ScmBusinessException("scm.spu.validate.attributeNotKey", "SPU只能录入关键属性");
            }
        }

        Set<String> boundAttributeIdSet = backCategoryAttributeRelationDao
                .listByBackCategoryIdSet(listCategoryPathIdSet(categoryId)).stream()
                .map(ScmBackCategoryAttributeRelationEntity::getAttributeId)
                .collect(Collectors.toSet());
        for (String attributeId : attributeIdSet) {
            if (!boundAttributeIdSet.contains(attributeId)) {
                throw new ScmBusinessException("scm.spu.validate.attributeNotBound", "属性未绑定该类目");
            }
        }

        for (ScmAttributeValueItemDto item : attributeValueList) {
            ScmAttributeValueEntity value = attributeValueDao.getById(item.getAttributeValueId());
            if (null == value || !item.getAttributeId().equals(value.getAttributeId())) {
                throw new ScmBusinessException("scm.spu.validate.attributeValueNotExists", "属性值不存在");
            }
        }
    }

    private Set<String> listCategoryPathIdSet(String categoryId) {
        Set<String> pathIdSet = new HashSet<>();
        String currentId = categoryId;
        while (StrUtil.isNotBlank(currentId) && pathIdSet.add(currentId)) {
            ScmBackCategoryEntity category = backCategoryDao.getById(currentId);
            if (null == category) {
                break;
            }
            currentId = category.getParentId();
        }
        return pathIdSet;
    }

    private void validateMediaList(List<ScmMediaFileItemDto> mediaList,
                                   Map<String, ScmSpuMediaEntity> existingMediaMap,
                                   boolean requireFiles) {
        if (CollectionUtil.isEmpty(mediaList)) {
            return;
        }
        Set<String> supportedGroupSet = Arrays.stream(ScmSpuAttachmentGroupEnum.values())
                .map(Enum::name)
                .collect(Collectors.toSet());
        Set<String> groupSet = new HashSet<>();
        for (ScmMediaFileItemDto item : mediaList) {
            String attachmentGroup = item.getAttachmentGroup();
            if (StrUtil.isBlank(attachmentGroup)) {
                throw new ScmBusinessException("scm.spu.validate.mediaGroupBlank", "媒体分组不能为空");
            }
            if (!supportedGroupSet.contains(attachmentGroup)) {
                throw new ScmBusinessException("scm.spu.validate.mediaGroupNotSupported", "媒体分组不支持");
            }
            if (!groupSet.add(attachmentGroup)) {
                throw new ScmBusinessException("scm.spu.validate.mediaGroupRepeat", "媒体分组不能重复");
            }
            // 修改时允许空集合，表示清空该分组附件
            if (requireFiles && CollectionUtil.isEmpty(item.getFileTempList())) {
                throw new ScmBusinessException("scm.spu.validate.mediaFileEmpty", "媒体文件不能为空");
            }
            // 只允许沿用当前SPU该分组下已存在的附件
            if (StrUtil.isNotBlank(item.getAttachmentId())) {
                ScmSpuMediaEntity existingMedia = existingMediaMap.get(attachmentGroup);
                if (null == existingMedia || !item.getAttachmentId().equals(existingMedia.getAttachmentId())) {
                    throw new ScmBusinessException("scm.spu.validate.mediaAttachmentInvalid",
                            "媒体附件不属于该SPU");
                }
            }
        }
    }

    private void saveAttributeValueList(String spuId, List<ScmAttributeValueItemDto> attributeValueList) {
        // sort 值大的排序靠前，保持入参顺序
        long sort = attributeValueList.size();
        for (ScmAttributeValueItemDto item : attributeValueList) {
            ScmSpuAttributeValueEntity entity = new ScmSpuAttributeValueEntity();
            entity.setSpuId(spuId);
            entity.setAttributeId(item.getAttributeId());
            entity.setAttributeValueId(item.getAttributeValueId());
            entity.setSort(sort--);
            spuAttributeValueDao.insert(entity);
        }
    }

    private void saveMediaList(String spuId, List<ScmMediaFileItemDto> mediaList) {
        if (CollectionUtil.isEmpty(mediaList)) {
            return;
        }
        for (ScmMediaFileItemDto item : mediaList) {
            String attachmentId = item.getAttachmentId();
            if (CollectionUtil.isNotEmpty(item.getFileTempList())) {
                if (StrUtil.isNotBlank(attachmentId)) {
                    // 沿用原附件，生成新版本
                    updateAttachmentVersion(spuId, item);
                } else {
                    attachmentId = createAttachment(spuId, item);
                }
            }

            ScmSpuMediaEntity entity = new ScmSpuMediaEntity();
            entity.setSpuId(spuId);
            entity.setAttachmentId(attachmentId);
            entity.setAttachmentGroup(item.getAttachmentGroup());
            spuMediaDao.insert(entity);
        }
    }

    /**
     * 增量应用媒体变更：列表项为空集合表示清空该分组，非空集合以传入的完整文件ID集合为准；
     * 未出现在列表中的分组保持不变。
     */
    private void applyMediaList(String spuId, List<ScmMediaFileItemDto> mediaList) {
        if (CollectionUtil.isEmpty(mediaList)) {
            return;
        }
        Map<String, ScmSpuMediaEntity> existingMediaMap = spuMediaDao.listBySpuId(spuId).stream()
                .collect(Collectors.toMap(ScmSpuMediaEntity::getAttachmentGroup, item -> item, (a, b) -> a));
        for (ScmMediaFileItemDto item : mediaList) {
            ScmSpuMediaEntity existingMedia = existingMediaMap.get(item.getAttachmentGroup());
            if (CollectionUtil.isEmpty(item.getFileTempList())) {
                // 空集合：清空该分组附件
                if (null != existingMedia) {
                    spuMediaDao.deleteById(existingMedia.getId());
                }
                continue;
            }
            if (null != existingMedia) {
                // 已有附件：按传入的完整文件集合生成新版本
                updateAttachmentVersion(spuId, item, existingMedia.getAttachmentId());
                continue;
            }
            String attachmentId = createAttachment(spuId, item);
            ScmSpuMediaEntity entity = new ScmSpuMediaEntity();
            entity.setSpuId(spuId);
            entity.setAttachmentId(attachmentId);
            entity.setAttachmentGroup(item.getAttachmentGroup());
            spuMediaDao.insert(entity);
        }
    }

    private String createAttachment(String spuId, ScmMediaFileItemDto item) {
        // 附件可能已存在（唯一键：实体+实体Id+分组）,追加版本而不是重复创建
        DataAttachmentUkRequest ukRequest = new DataAttachmentUkRequest();
        ukRequest.setEntity(ModuleEntityEnum.SCM_SPU);
        ukRequest.setEntityId(spuId);
        ukRequest.setAttachmentGroup(item.getAttachmentGroup());
        DataAttachmentDetailOutputDto existAttachment = attachmentClient.detailByUk(ukRequest);
        if (null != existAttachment) {
            updateAttachmentVersion(spuId, item, existAttachment.getId());
            return existAttachment.getId();
        }

        DataAttachmentCreateInputDto inputDto = new DataAttachmentCreateInputDto();
        inputDto.setEntity(ModuleEntityEnum.SCM_SPU);
        inputDto.setEntityId(spuId);
        inputDto.setAttachmentGroup(item.getAttachmentGroup());
        inputDto.setExpireTime(AttachmentExpireTimeUtil.permanent());
        inputDto.setChangeDesc("新增SPU媒体");
        inputDto.setFileTempList(buildFileTempList(item.getFileTempList()));
        String attachmentId = attachmentClient.create(inputDto);

        attachmentOperationLogPublisher.publish(attachmentId, DataAttachmentOperationTypeEnum.UPLOAD,
                OperateSourceEnum.ADMIN_APP, ModuleEnum.SCM);
        return attachmentId;
    }

    private void updateAttachmentVersion(String spuId, ScmMediaFileItemDto item) {
        updateAttachmentVersion(spuId, item, item.getAttachmentId());
    }

    private void updateAttachmentVersion(String spuId, ScmMediaFileItemDto item, String attachmentId) {
        DataAttachmentVersionUpdateInputDto inputDto = new DataAttachmentVersionUpdateInputDto();
        inputDto.setEntity(ModuleEntityEnum.SCM_SPU);
        inputDto.setEntityId(spuId);
        inputDto.setAttachmentGroup(item.getAttachmentGroup());
        inputDto.setChangeDesc("修改SPU媒体");
        inputDto.setFileTempList(buildFileTempList(item.getFileTempList()));
        attachmentVersionClient.update(inputDto);

        attachmentOperationLogPublisher.publish(attachmentId, DataAttachmentOperationTypeEnum.UPDATE,
                OperateSourceEnum.ADMIN_APP, ModuleEnum.SCM);
    }

    private List<DataFileTempCreateDto> buildFileTempList(List<ScmMediaFileItemDto.FileTempItem> fileTempList) {
        List<DataFileTempCreateDto> result = new ArrayList<>(fileTempList.size());
        long sort = fileTempList.size();
        for (ScmMediaFileItemDto.FileTempItem item : fileTempList) {
            DataFileTempCreateDto fileTemp = new DataFileTempCreateDto();
            fileTemp.setFileId(item.getFileId());
            // sort 值大的排序靠前，保持入参顺序
            fileTemp.setSort(null == item.getSort() ? sort : item.getSort());
            fileTemp.setFeatures(item.getFeatures());
            result.add(fileTemp);
            sort--;
        }
        return result;
    }

    private List<ScmAttributeValueItemDto> listAttributeValue(String spuId) {
        List<ScmSpuAttributeValueEntity> entityList = spuAttributeValueDao.listBySpuId(spuId);
        if (CollectionUtil.isEmpty(entityList)) {
            return List.of();
        }
        return entityList.stream()
                .map(entity -> {
                    ScmAttributeValueItemDto item = new ScmAttributeValueItemDto();
                    item.setAttributeId(entity.getAttributeId());
                    item.setAttributeValueId(entity.getAttributeValueId());
                    return item;
                })
                .collect(Collectors.toList());
    }

    private List<ScmMediaItemDto> listMedia(String spuId) {
        List<ScmSpuMediaEntity> entityList = spuMediaDao.listBySpuId(spuId);
        if (CollectionUtil.isEmpty(entityList)) {
            return List.of();
        }
        return entityList.stream()
                .map(item -> {
                    ScmMediaItemDto media = new ScmMediaItemDto();
                    media.setAttachmentId(item.getAttachmentId());
                    media.setAttachmentGroup(item.getAttachmentGroup());
                    return media;
                })
                .collect(Collectors.toList());
    }
}
