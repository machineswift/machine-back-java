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
import com.machine.client.data.merchant.IDataMerchantClient;
import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
import com.machine.client.scm.product.dto.ScmMediaFileItemDto;
import com.machine.client.scm.product.dto.ScmMediaItemDto;
import com.machine.client.scm.product.dto.ScmSaleAttributeItemDto;
import com.machine.client.scm.product.dto.input.ScmProductAuditInputDto;
import com.machine.client.scm.product.dto.input.ScmProductCreateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductQueryPageInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateFreightTemplateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateSaleStatusInputDto;
import com.machine.client.scm.product.dto.output.ScmProductDetailOutputDto;
import com.machine.client.scm.product.dto.output.ScmProductListOutputDto;
import com.machine.client.scm.product.dto.output.ScmSkuOutputDto;
import com.machine.client.scm.product.dto.output.ScmSpuDetailOutputDto;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.base.ModuleEnum;
import com.machine.sdk.base.envm.base.audit.OperateSourceEnum;
import com.machine.sdk.base.envm.data.filecenter.attachment.DataAttachmentOperationTypeEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.envm.scm.category.ScmAttributeTypeEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductAttachmentGroupEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductBusinessStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductRiskStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductSaleStatusEnum;
import com.machine.sdk.base.exception.scm.ScmBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.scm.attribute.dao.IScmAttributeDao;
import com.machine.service.scm.attribute.dao.IScmAttributeValueDao;
import com.machine.service.scm.attribute.dao.IScmBackCategoryAttributeRelationDao;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmAttributeEntity;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmAttributeValueEntity;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmBackCategoryAttributeRelationEntity;
import com.machine.service.scm.category.dao.IScmBackCategoryDao;
import com.machine.service.scm.category.dao.mapper.entity.ScmBackCategoryEntity;
import com.machine.service.scm.freight.dao.IScmFreightTemplateDao;
import com.machine.service.scm.freight.dao.mapper.entity.ScmFreightTemplateEntity;
import com.machine.service.scm.product.dao.IScmProductAttributeValueDao;
import com.machine.service.scm.product.dao.IScmProductDao;
import com.machine.service.scm.product.dao.IScmProductMediaDao;
import com.machine.service.scm.product.dao.IScmSkuAttributeValueDao;
import com.machine.service.scm.product.dao.IScmSkuDao;
import com.machine.service.scm.product.dao.IScmSkuMediaDao;
import com.machine.service.scm.product.dao.IScmSkuSnDao;
import com.machine.service.scm.product.dao.IScmSpuAttributeValueDao;
import com.machine.service.scm.product.dao.IScmSpuDao;
import com.machine.service.scm.product.dao.IScmSpuMediaDao;
import com.machine.service.scm.product.dao.mapper.entity.ScmProductAttributeValueEntity;
import com.machine.service.scm.product.dao.mapper.entity.ScmProductEntity;
import com.machine.service.scm.product.dao.mapper.entity.ScmProductMediaEntity;
import com.machine.service.scm.product.dao.mapper.entity.ScmSkuEntity;
import com.machine.service.scm.product.dao.mapper.entity.ScmSpuEntity;
import com.machine.service.scm.product.service.IScmProductService;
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
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ScmProductServiceImpl implements IScmProductService {

    @Autowired
    private IScmProductDao productDao;

    @Autowired
    private IScmProductAttributeValueDao productAttributeValueDao;

    @Autowired
    private IScmProductMediaDao productMediaDao;

    @Autowired
    private IScmSkuDao skuDao;

    @Autowired
    private IScmSkuAttributeValueDao skuAttributeValueDao;

    @Autowired
    private IScmSkuMediaDao skuMediaDao;

    @Autowired
    private IScmSkuSnDao skuSnDao;

    @Autowired
    private IScmSpuDao spuDao;

    @Autowired
    private IScmSpuAttributeValueDao spuAttributeValueDao;

    @Autowired
    private IScmSpuMediaDao spuMediaDao;

    @Autowired
    private IScmAttributeDao attributeDao;

    @Autowired
    private IScmAttributeValueDao attributeValueDao;

    @Autowired
    private IScmBackCategoryAttributeRelationDao backCategoryAttributeRelationDao;

    @Autowired
    private IScmBackCategoryDao backCategoryDao;

    @Autowired
    private IScmFreightTemplateDao freightTemplateDao;

    @Autowired
    private RedisScmBackCategoryCache cacheScmBackCategory;

    @Autowired
    private IDataMerchantClient merchantClient;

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
    public String create(ScmProductCreateInputDto inputDto) {
        ScmSpuEntity spu = getSpuOrThrow(inputDto.getSpuId());
        validateMerchant(inputDto.getMerchantId());
        if (null != productDao.getBySpuIdAndMerchantId(inputDto.getSpuId(), inputDto.getMerchantId())) {
            throw new ScmBusinessException("scm.product.create.exists", "该商家已存在该SPU的商品");
        }
        validateFreightTemplate(inputDto.getMerchantId(), inputDto.getFreightTemplateId());
        validateAttributeValueList(spu.getCategoryId(), inputDto.getAttributeValueList());
        validateSaleAttributeList(spu.getCategoryId(), inputDto.getSaleAttributeList());
        validateMediaList(inputDto.getMediaList(), Map.of(), true);

        ScmProductEntity entity = new ScmProductEntity();
        entity.setSpuId(inputDto.getSpuId());
        entity.setMerchantId(inputDto.getMerchantId());
        entity.setFreightTemplateId(inputDto.getFreightTemplateId());
        // 编码由数据服务统一生成
        entity.setCode(leaf4ScmCodeClient.productCode());
        entity.setName(inputDto.getName());
        entity.setSlogan(StrUtil.nullToEmpty(inputDto.getSlogan()));
        // 审核与销售状态由流程驱动，创建时为草稿、未提交审核、未上架
        entity.setAuditStatus(PceAuditStatusEnum.NOT_SUBMITTED);
        entity.setBusinessStatus(ScmProductBusinessStatusEnum.DRAFT);
        entity.setSaleStatus(ScmProductSaleStatusEnum.OFF_SHELF);
        entity.setRiskStatus(ScmProductRiskStatusEnum.NORMAL);
        entity.setSort(null == inputDto.getSort() ? 0L : inputDto.getSort());
        entity.setFeatures(inputDto.getFeatures());

        String productId = productDao.insert(entity);
        saveAttributeValueList(productId, inputDto.getAttributeValueList());
        saveMediaList(productId, inputDto.getMediaList());
        return productId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(IdRequest request) {
        ScmProductEntity entity = productDao.getById(request.getId());
        if (null == entity) {
            return;
        }
        if (PceAuditStatusEnum.PENDING == entity.getAuditStatus()) {
            throw new ScmBusinessException("scm.product.delete.auditing", "商品审核中，不允许删除");
        }
        if (ScmProductSaleStatusEnum.ON_SALE == entity.getSaleStatus()) {
            throw new ScmBusinessException("scm.product.delete.onSale", "在售商品不允许删除，请先下架");
        }
        // 仅草稿态商品可删除，已生效商品应走归档
        if (ScmProductBusinessStatusEnum.DRAFT != entity.getBusinessStatus()) {
            throw new ScmBusinessException("scm.product.delete.statusInvalid", "仅草稿状态商品允许删除");
        }

        for (ScmSkuEntity sku : skuDao.listByProductId(entity.getId())) {
            skuAttributeValueDao.deleteBySkuId(sku.getId());
            skuMediaDao.deleteBySkuId(sku.getId());
            skuSnDao.deleteBySkuId(sku.getId());
            skuDao.deleteById(sku.getId());
        }
        productAttributeValueDao.deleteByProductId(entity.getId());
        productMediaDao.deleteByProductId(entity.getId());
        productDao.deleteById(entity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ScmProductUpdateInputDto inputDto) {
        ScmProductEntity oldEntity = getEntityOrThrow(inputDto.getId());
        validateNotAuditing(oldEntity, "修改");
        ScmSpuEntity spu = getSpuOrThrow(oldEntity.getSpuId());

        // 属性为空集合表示清空，不传表示不修改
        if (null != inputDto.getAttributeValueList()) {
            validateAttributeValueList(spu.getCategoryId(), inputDto.getAttributeValueList());
        }
        if (null != inputDto.getSaleAttributeList()) {
            validateSaleAttributeList(spu.getCategoryId(), inputDto.getSaleAttributeList());
        }
        Map<String, ScmProductMediaEntity> oldMediaMap = productMediaDao.listByProductId(oldEntity.getId()).stream()
                .collect(Collectors.toMap(ScmProductMediaEntity::getAttachmentGroup, item -> item, (a, b) -> a));
        validateMediaList(inputDto.getMediaList(), oldMediaMap, false);

        ScmProductEntity entity = new ScmProductEntity();
        entity.setId(oldEntity.getId());
        entity.setName(inputDto.getName());
        // slogan 非空列，使用空串表示清空
        entity.setSlogan(StrUtil.nullToEmpty(inputDto.getSlogan()));
        entity.setSort(inputDto.getSort());
        entity.setFeatures(inputDto.getFeatures());
        productDao.update(entity);

        if (null != inputDto.getAttributeValueList()) {
            productAttributeValueDao.deleteByProductId(oldEntity.getId());
            saveAttributeValueList(oldEntity.getId(), inputDto.getAttributeValueList());
        }
        if (null != inputDto.getMediaList()) {
            applyMediaList(oldEntity.getId(), inputDto.getMediaList());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFreightTemplate(ScmProductUpdateFreightTemplateInputDto inputDto) {
        ScmProductEntity oldEntity = getEntityOrThrow(inputDto.getId());
        validateNotAuditing(oldEntity, "设置运费模板");
        validateFreightTemplate(oldEntity.getMerchantId(), inputDto.getFreightTemplateId());
        productDao.updateFreightTemplateId(oldEntity.getId(), inputDto.getFreightTemplateId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAudit(IdRequest request) {
        ScmProductEntity entity = getEntityOrThrow(request.getId());
        if (!isAuditEditable(entity)) {
            throw new ScmBusinessException("scm.product.submitAudit.statusInvalid", "当前审核状态不允许提交审核");
        }
        // TODO 接入流程引擎后：在此启动审核流程，并记录流程实例ID
        updateAuditStatus(entity.getId(), PceAuditStatusEnum.PENDING);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawAudit(IdRequest request) {
        ScmProductEntity entity = getEntityOrThrow(request.getId());
        if (PceAuditStatusEnum.PENDING != entity.getAuditStatus()) {
            throw new ScmBusinessException("scm.product.withdrawAudit.statusInvalid", "只有待审核状态可以撤回");
        }
        // TODO 接入流程引擎后：在此取消审核流程实例
        updateAuditStatus(entity.getId(), PceAuditStatusEnum.CANCELLED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(ScmProductAuditInputDto inputDto) {
        ScmProductEntity entity = getEntityOrThrow(inputDto.getId());
        if (PceAuditStatusEnum.PENDING != entity.getAuditStatus()) {
            throw new ScmBusinessException("scm.product.audit.statusInvalid", "只有待审核状态可以审核");
        }
        boolean approved = Boolean.TRUE.equals(inputDto.getApproved());
        ScmProductEntity updateEntity = new ScmProductEntity();
        updateEntity.setId(entity.getId());
        updateEntity.setAuditStatus(approved ? PceAuditStatusEnum.APPROVED : PceAuditStatusEnum.REJECTED);
        // 审核通过后转为生效中，被拒绝则保持草稿
        updateEntity.setBusinessStatus(approved ? ScmProductBusinessStatusEnum.ACTIVE : ScmProductBusinessStatusEnum.DRAFT);
        productDao.update(updateEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleStatus(ScmProductUpdateSaleStatusInputDto inputDto) {
        ScmProductEntity entity = getEntityOrThrow(inputDto.getId());
        ScmProductSaleStatusEnum targetStatus = inputDto.getSaleStatus();
        if (targetStatus == entity.getSaleStatus()) {
            return;
        }

        ScmProductEntity updateEntity = new ScmProductEntity();
        updateEntity.setId(entity.getId());
        updateEntity.setSaleStatus(targetStatus);
        if (ScmProductSaleStatusEnum.ON_SALE == targetStatus) {
            if (PceAuditStatusEnum.APPROVED != entity.getAuditStatus()) {
                throw new ScmBusinessException("scm.product.onSale.auditNotApproved", "商品审核未通过，不允许上架");
            }
            updateEntity.setOnSaleTime(System.currentTimeMillis());
            updateEntity.setOffSaleReason(StrUtil.EMPTY);
        } else {
            if (ScmProductSaleStatusEnum.ON_SALE != entity.getSaleStatus()) {
                throw new ScmBusinessException("scm.product.offSale.statusInvalid", "仅在售商品可以下架");
            }
            if (StrUtil.isBlank(inputDto.getReason())) {
                throw new ScmBusinessException("scm.product.offSale.reasonRequired", "下架原因不能为空");
            }
            updateEntity.setOffSaleTime(System.currentTimeMillis());
            updateEntity.setOffSaleReason(inputDto.getReason());
        }
        productDao.update(updateEntity);
    }

    @Override
    public ScmProductDetailOutputDto getById(IdRequest request) {
        ScmProductEntity entity = productDao.getById(request.getId());
        if (null == entity) {
            return null;
        }
        ScmProductDetailOutputDto outputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmProductDetailOutputDto.class);
        outputDto.setSpu(buildSpuDetail(entity.getSpuId()));
        outputDto.setAttributeValueList(listAttributeValue(entity.getId()));
        outputDto.setMediaList(listMedia(entity.getId()));
        List<ScmSkuOutputDto> skuList = buildSkuList(entity.getId());
        outputDto.setSkuList(skuList);
        outputDto.setSaleAttributeList(buildSaleAttributeList(skuList));
        return outputDto;
    }

    @Override
    public PageResponse<ScmProductListOutputDto> selectPage(ScmProductQueryPageInputDto inputDto) {
        // 商品无类目字段，SPU 维度的筛选条件统一折算成 spuIdIn 后交由 XML 分页
        Set<String> spuIdIn = null;
        if (CollectionUtil.isNotEmpty(inputDto.getCategoryIdSet())) {
            Set<String> expandedCategoryIdSet =
                    cacheScmBackCategory.recursionSubIdSet(inputDto.getCategoryIdSet());
            if (expandedCategoryIdSet.isEmpty()) {
                return new PageResponse<>(inputDto.getCurrent(), inputDto.getSize(), 0L);
            }
            spuIdIn = new HashSet<>(spuDao.listIdByCategoryIdIn(expandedCategoryIdSet));
        }

        if (CollectionUtil.isNotEmpty(inputDto.getSpuIdSet())) {
            if (null == spuIdIn) {
                spuIdIn = new HashSet<>(inputDto.getSpuIdSet());
            } else {
                spuIdIn.retainAll(inputDto.getSpuIdSet());
            }
        }
        if (null != spuIdIn && spuIdIn.isEmpty()) {
            return new PageResponse<>(inputDto.getCurrent(), inputDto.getSize(), 0L);
        }

        IPage<ScmProductEntity> page = productDao.selectPage(inputDto, spuIdIn);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<ScmProductListOutputDto> records = page.getRecords().stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmProductListOutputDto.class))
                .collect(Collectors.toList());
        return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    private ScmProductEntity getEntityOrThrow(String id) {
        ScmProductEntity entity = productDao.getById(id);
        if (null == entity) {
            throw new ScmBusinessException("scm.product.update.notExists", "商品不存在");
        }
        return entity;
    }

    private ScmSpuEntity getSpuOrThrow(String spuId) {
        ScmSpuEntity spu = spuDao.getById(spuId);
        if (null == spu) {
            throw new ScmBusinessException("scm.product.validate.spuNotExists", "SPU不存在");
        }
        return spu;
    }

    private void validateMerchant(String merchantId) {
        if (null == merchantClient.detail(new IdRequest(merchantId))) {
            throw new ScmBusinessException("scm.product.validate.merchantNotExists", "商家不存在");
        }
    }

    private void validateFreightTemplate(String merchantId, String freightTemplateId) {
        if (StrUtil.isBlank(freightTemplateId)) {
            return;
        }
        ScmFreightTemplateEntity template = freightTemplateDao.getById(freightTemplateId);
        if (null == template) {
            throw new ScmBusinessException("scm.product.validate.freightTemplateNotExists", "运费模板不存在");
        }
        if (!merchantId.equals(template.getMerchantId())) {
            throw new ScmBusinessException("scm.product.validate.freightTemplateInvalid", "运费模板不属于该商家");
        }
    }

    /**
     * 审核状态仅在未进入审核流程或已被拒绝/取消时允许修改
     */
    private boolean isAuditEditable(ScmProductEntity entity) {
        PceAuditStatusEnum auditStatus = entity.getAuditStatus();
        return null == auditStatus
                || PceAuditStatusEnum.NOT_SUBMITTED == auditStatus
                || PceAuditStatusEnum.REJECTED == auditStatus
                || PceAuditStatusEnum.CANCELLED == auditStatus;
    }

    private void validateNotAuditing(ScmProductEntity entity, String action) {
        if (PceAuditStatusEnum.PENDING == entity.getAuditStatus()) {
            throw new ScmBusinessException("scm.product.validate.auditing", "商品审核中，不允许" + action);
        }
    }

    private void updateAuditStatus(String id, PceAuditStatusEnum auditStatus) {
        ScmProductEntity entity = new ScmProductEntity();
        entity.setId(id);
        entity.setAuditStatus(auditStatus);
        productDao.update(entity);
    }

    private void validateAttributeValueList(String categoryId, List<ScmAttributeValueItemDto> attributeValueList) {
        if (CollectionUtil.isEmpty(attributeValueList)) {
            return;
        }
        Set<String> attributeIdSet = attributeValueList.stream()
                .map(ScmAttributeValueItemDto::getAttributeId)
                .collect(Collectors.toSet());
        if (attributeIdSet.size() != attributeValueList.size()) {
            throw new ScmBusinessException("scm.product.validate.attributeRepeat", "同一属性不能重复录入");
        }
        validateBoundAttributeIdSet(categoryId, attributeIdSet, ScmAttributeTypeEnum.SPEC, "商品属性只能录入一般属性");

        for (ScmAttributeValueItemDto item : attributeValueList) {
            ScmAttributeValueEntity value = attributeValueDao.getById(item.getAttributeValueId());
            if (null == value || !item.getAttributeId().equals(value.getAttributeId())) {
                throw new ScmBusinessException("scm.product.validate.attributeValueNotExists", "属性值不存在");
            }
        }
    }

    private void validateSaleAttributeList(String categoryId, List<ScmSaleAttributeItemDto> saleAttributeList) {
        if (CollectionUtil.isEmpty(saleAttributeList)) {
            return;
        }
        Set<String> attributeIdSet = saleAttributeList.stream()
                .map(ScmSaleAttributeItemDto::getAttributeId)
                .collect(Collectors.toSet());
        if (attributeIdSet.size() != saleAttributeList.size()) {
            throw new ScmBusinessException("scm.product.validate.saleAttributeRepeat", "同一销售属性不能重复录入");
        }
        validateBoundAttributeIdSet(categoryId, attributeIdSet, ScmAttributeTypeEnum.SALE, "销售属性只能录入销售属性");

        for (ScmSaleAttributeItemDto item : saleAttributeList) {
            if (CollectionUtil.isEmpty(item.getAttributeValueIdList())) {
                throw new ScmBusinessException("scm.product.validate.saleAttributeValueEmpty", "销售属性值不能为空");
            }
            if (item.getAttributeValueIdList().size() != new HashSet<>(item.getAttributeValueIdList()).size()) {
                throw new ScmBusinessException("scm.product.validate.saleAttributeValueRepeat", "销售属性值不能重复");
            }
            for (String attributeValueId : item.getAttributeValueIdList()) {
                ScmAttributeValueEntity value = attributeValueDao.getById(attributeValueId);
                if (null == value || !item.getAttributeId().equals(value.getAttributeId())) {
                    throw new ScmBusinessException("scm.product.validate.saleAttributeValueNotExists", "销售属性值不存在");
                }
            }
        }
    }

    /**
     * 校验属性存在、类型符合要求且已绑定到商品所属类目
     */
    private void validateBoundAttributeIdSet(String categoryId,
                                             Set<String> attributeIdSet,
                                             ScmAttributeTypeEnum expectedType,
                                             String typeInvalidMessage) {
        List<ScmAttributeEntity> attributeList = attributeDao.listByIdSet(attributeIdSet);
        if (CollectionUtil.isEmpty(attributeList) || attributeList.size() != attributeIdSet.size()) {
            throw new ScmBusinessException("scm.product.validate.attributeNotExists", "属性不存在");
        }
        for (ScmAttributeEntity attribute : attributeList) {
            if (expectedType != attribute.getAttributeType()) {
                throw new ScmBusinessException("scm.product.validate.attributeTypeInvalid", typeInvalidMessage);
            }
        }

        Set<String> boundAttributeIdSet = backCategoryAttributeRelationDao
                .listByBackCategoryIdSet(listCategoryPathIdSet(categoryId)).stream()
                .map(ScmBackCategoryAttributeRelationEntity::getAttributeId)
                .collect(Collectors.toSet());
        for (String attributeId : attributeIdSet) {
            if (!boundAttributeIdSet.contains(attributeId)) {
                throw new ScmBusinessException("scm.product.validate.attributeNotBound", "属性未绑定该类目");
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

    private void saveAttributeValueList(String productId, List<ScmAttributeValueItemDto> attributeValueList) {
        if (CollectionUtil.isEmpty(attributeValueList)) {
            return;
        }
        // sort 值大的排序靠前，保持入参顺序
        long sort = attributeValueList.size();
        for (ScmAttributeValueItemDto item : attributeValueList) {
            ScmProductAttributeValueEntity entity = new ScmProductAttributeValueEntity();
            entity.setProductId(productId);
            entity.setAttributeId(item.getAttributeId());
            entity.setAttributeValueId(item.getAttributeValueId());
            entity.setSort(sort--);
            productAttributeValueDao.insert(entity);
        }
    }

    private void validateMediaList(List<ScmMediaFileItemDto> mediaList,
                                   Map<String, ScmProductMediaEntity> existingMediaMap,
                                   boolean requireFiles) {
        if (CollectionUtil.isEmpty(mediaList)) {
            return;
        }
        Set<String> supportedGroupSet = Arrays.stream(ScmProductAttachmentGroupEnum.values())
                .map(Enum::name)
                .collect(Collectors.toSet());
        Set<String> groupSet = new HashSet<>();
        for (ScmMediaFileItemDto item : mediaList) {
            String attachmentGroup = item.getAttachmentGroup();
            if (StrUtil.isBlank(attachmentGroup)) {
                throw new ScmBusinessException("scm.product.validate.mediaGroupBlank", "媒体分组不能为空");
            }
            if (!supportedGroupSet.contains(attachmentGroup)) {
                throw new ScmBusinessException("scm.product.validate.mediaGroupNotSupported", "媒体分组不支持");
            }
            if (!groupSet.add(attachmentGroup)) {
                throw new ScmBusinessException("scm.product.validate.mediaGroupRepeat", "媒体分组不能重复");
            }
            // 修改时允许空集合，表示清空该分组附件
            if (requireFiles && CollectionUtil.isEmpty(item.getFileTempList())) {
                throw new ScmBusinessException("scm.product.validate.mediaFileEmpty", "媒体文件不能为空");
            }
            // 只允许沿用当前商品该分组下已存在的附件
            if (StrUtil.isNotBlank(item.getAttachmentId())) {
                ScmProductMediaEntity existingMedia = existingMediaMap.get(attachmentGroup);
                if (null == existingMedia || !item.getAttachmentId().equals(existingMedia.getAttachmentId())) {
                    throw new ScmBusinessException("scm.product.validate.mediaAttachmentInvalid",
                            "媒体附件不属于该商品");
                }
            }
        }
    }

    /**
     * 新增商品时写入媒体：每个分组对应一个附件
     */
    private void saveMediaList(String productId, List<ScmMediaFileItemDto> mediaList) {
        if (CollectionUtil.isEmpty(mediaList)) {
            return;
        }
        for (ScmMediaFileItemDto item : mediaList) {
            String attachmentId = item.getAttachmentId();
            if (CollectionUtil.isNotEmpty(item.getFileTempList())) {
                if (StrUtil.isNotBlank(attachmentId)) {
                    updateAttachmentVersion(productId, item);
                } else {
                    attachmentId = createAttachment(productId, item);
                }
            }

            ScmProductMediaEntity entity = new ScmProductMediaEntity();
            entity.setProductId(productId);
            entity.setAttachmentId(attachmentId);
            entity.setAttachmentGroup(item.getAttachmentGroup());
            productMediaDao.insert(entity);
        }
    }

    /**
     * 增量应用媒体变更：列表项为空集合表示清空该分组，非空集合以传入的完整文件ID集合为准；
     * 未出现在列表中的分组保持不变。
     */
    private void applyMediaList(String productId, List<ScmMediaFileItemDto> mediaList) {
        if (CollectionUtil.isEmpty(mediaList)) {
            return;
        }
        Map<String, ScmProductMediaEntity> existingMediaMap = productMediaDao.listByProductId(productId).stream()
                .collect(Collectors.toMap(ScmProductMediaEntity::getAttachmentGroup, item -> item, (a, b) -> a));
        for (ScmMediaFileItemDto item : mediaList) {
            ScmProductMediaEntity existingMedia = existingMediaMap.get(item.getAttachmentGroup());
            if (CollectionUtil.isEmpty(item.getFileTempList())) {
                // 空集合：清空该分组附件
                if (null != existingMedia) {
                    productMediaDao.deleteById(existingMedia.getId());
                }
                continue;
            }
            if (null != existingMedia) {
                // 已有附件：按传入的完整文件集合生成新版本
                updateAttachmentVersion(productId, item, existingMedia.getAttachmentId());
                continue;
            }
            String attachmentId = createAttachment(productId, item);
            ScmProductMediaEntity entity = new ScmProductMediaEntity();
            entity.setProductId(productId);
            entity.setAttachmentId(attachmentId);
            entity.setAttachmentGroup(item.getAttachmentGroup());
            productMediaDao.insert(entity);
        }
    }

    private String createAttachment(String productId, ScmMediaFileItemDto item) {
        // 附件可能已存在（唯一键：实体+实体Id+分组）,生成新版本而不是重复创建
        DataAttachmentUkRequest ukRequest = new DataAttachmentUkRequest();
        ukRequest.setEntity(ModuleEntityEnum.SCM_PRODUCT);
        ukRequest.setEntityId(productId);
        ukRequest.setAttachmentGroup(item.getAttachmentGroup());
        DataAttachmentDetailOutputDto existAttachment = attachmentClient.detailByUk(ukRequest);
        if (null != existAttachment) {
            updateAttachmentVersion(productId, item, existAttachment.getId());
            return existAttachment.getId();
        }

        DataAttachmentCreateInputDto inputDto = new DataAttachmentCreateInputDto();
        inputDto.setEntity(ModuleEntityEnum.SCM_PRODUCT);
        inputDto.setEntityId(productId);
        inputDto.setAttachmentGroup(item.getAttachmentGroup());
        inputDto.setExpireTime(AttachmentExpireTimeUtil.permanent());
        inputDto.setChangeDesc("新增商品媒体");
        inputDto.setFileTempList(buildFileTempList(item.getFileTempList()));
        String attachmentId = attachmentClient.create(inputDto);

        attachmentOperationLogPublisher.publish(attachmentId, DataAttachmentOperationTypeEnum.UPLOAD,
                OperateSourceEnum.ADMIN_APP, ModuleEnum.SCM);
        return attachmentId;
    }

    private void updateAttachmentVersion(String productId, ScmMediaFileItemDto item) {
        updateAttachmentVersion(productId, item, item.getAttachmentId());
    }

    private void updateAttachmentVersion(String productId, ScmMediaFileItemDto item, String attachmentId) {
        DataAttachmentVersionUpdateInputDto inputDto = new DataAttachmentVersionUpdateInputDto();
        inputDto.setEntity(ModuleEntityEnum.SCM_PRODUCT);
        inputDto.setEntityId(productId);
        inputDto.setAttachmentGroup(item.getAttachmentGroup());
        inputDto.setChangeDesc("修改商品媒体");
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

    private ScmSpuDetailOutputDto buildSpuDetail(String spuId) {
        ScmSpuEntity spu = spuDao.getById(spuId);
        if (null == spu) {
            return null;
        }
        ScmSpuDetailOutputDto outputDto = JSONUtil.toBean(JSONUtil.toJsonStr(spu), ScmSpuDetailOutputDto.class);
        outputDto.setAttributeValueList(spuAttributeValueDao.listBySpuId(spuId).stream()
                .map(item -> {
                    ScmAttributeValueItemDto dto = new ScmAttributeValueItemDto();
                    dto.setAttributeId(item.getAttributeId());
                    dto.setAttributeValueId(item.getAttributeValueId());
                    return dto;
                })
                .collect(Collectors.toList()));
        outputDto.setMediaList(spuMediaDao.listBySpuId(spuId).stream()
                .map(item -> buildMediaItem(item.getAttachmentId(), item.getAttachmentGroup()))
                .collect(Collectors.toList()));
        return outputDto;
    }

    private List<ScmAttributeValueItemDto> listAttributeValue(String productId) {
        return productAttributeValueDao.listByProductId(productId).stream()
                .map(item -> {
                    ScmAttributeValueItemDto dto = new ScmAttributeValueItemDto();
                    dto.setAttributeId(item.getAttributeId());
                    dto.setAttributeValueId(item.getAttributeValueId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    private List<ScmMediaItemDto> listMedia(String productId) {
        return productMediaDao.listByProductId(productId).stream()
                .map(item -> buildMediaItem(item.getAttachmentId(), item.getAttachmentGroup()))
                .collect(Collectors.toList());
    }

    private List<ScmSkuOutputDto> buildSkuList(String productId) {
        List<ScmSkuEntity> skuEntityList = skuDao.listByProductId(productId);
        if (CollectionUtil.isEmpty(skuEntityList)) {
            return List.of();
        }
        List<ScmSkuOutputDto> skuList = new ArrayList<>(skuEntityList.size());
        for (ScmSkuEntity sku : skuEntityList) {
            ScmSkuOutputDto outputDto = JSONUtil.toBean(JSONUtil.toJsonStr(sku), ScmSkuOutputDto.class);
            outputDto.setAttributeValueList(skuAttributeValueDao.listBySkuId(sku.getId()).stream()
                    .map(item -> {
                        ScmAttributeValueItemDto dto = new ScmAttributeValueItemDto();
                        dto.setAttributeId(item.getAttributeId());
                        dto.setAttributeValueId(item.getAttributeValueId());
                        return dto;
                    })
                    .collect(Collectors.toList()));
            outputDto.setMediaList(skuMediaDao.listBySkuId(sku.getId()).stream()
                    .map(item -> buildMediaItem(item.getAttachmentId(), item.getAttachmentGroup()))
                    .collect(Collectors.toList()));
            skuList.add(outputDto);
        }
        return skuList;
    }

    /**
     * 商品销售属性由 SKU 组合反推：属性 -> 已使用的属性值集合
     */
    private List<ScmSaleAttributeItemDto> buildSaleAttributeList(List<ScmSkuOutputDto> skuList) {
        if (CollectionUtil.isEmpty(skuList)) {
            return List.of();
        }
        Map<String, LinkedHashSet<String>> attributeValueMap = new LinkedHashMap<>();
        for (ScmSkuOutputDto sku : skuList) {
            if (CollectionUtil.isEmpty(sku.getAttributeValueList())) {
                continue;
            }
            for (ScmAttributeValueItemDto item : sku.getAttributeValueList()) {
                if (StrUtil.isBlank(item.getAttributeId()) || StrUtil.isBlank(item.getAttributeValueId())) {
                    continue;
                }
                attributeValueMap.computeIfAbsent(item.getAttributeId(), key -> new LinkedHashSet<>())
                        .add(item.getAttributeValueId());
            }
        }
        List<ScmSaleAttributeItemDto> saleAttributeList = new ArrayList<>(attributeValueMap.size());
        attributeValueMap.forEach((attributeId, attributeValueIdSet) -> {
            ScmSaleAttributeItemDto item = new ScmSaleAttributeItemDto();
            item.setAttributeId(attributeId);
            item.setAttributeValueIdList(new ArrayList<>(attributeValueIdSet));
            saleAttributeList.add(item);
        });
        return saleAttributeList;
    }

    private ScmMediaItemDto buildMediaItem(String attachmentId,
                                           String attachmentGroup) {
        ScmMediaItemDto item = new ScmMediaItemDto();
        item.setAttachmentId(attachmentId);
        item.setAttachmentGroup(attachmentGroup);
        return item;
    }
}
