package com.machine.service.scm.product.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.data.filecenter.attachment.IDataAttachmentClient;
import com.machine.client.data.filecenter.attachment.IDataAttachmentVersionClient;
import com.machine.client.data.filecenter.attachment.dto.DataFileTempCreateDto;
import com.machine.client.data.filecenter.attachment.dto.input.DataAttachmentCreateInputDto;
import com.machine.client.data.filecenter.attachment.dto.input.DataAttachmentUkRequest;
import com.machine.client.data.filecenter.attachment.dto.input.DataAttachmentVersionUpdateInputDto;
import com.machine.client.data.filecenter.attachment.dto.output.DataAttachmentDetailOutputDto;
import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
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
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.base.ModuleEnum;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.base.audit.OperateSourceEnum;
import com.machine.sdk.base.envm.data.filecenter.attachment.DataAttachmentOperationTypeEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.envm.scm.category.ScmAttributeTypeEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductSaleStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmSkuAttachmentGroupEnum;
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
import com.machine.service.scm.product.dao.IScmProductAttributeValueDao;
import com.machine.service.scm.product.dao.IScmProductDao;
import com.machine.service.scm.product.dao.IScmSkuAttributeValueDao;
import com.machine.service.scm.product.dao.IScmSkuDao;
import com.machine.service.scm.product.dao.IScmSkuMediaDao;
import com.machine.service.scm.product.dao.IScmSkuSnDao;
import com.machine.service.scm.product.dao.IScmSpuAttributeValueDao;
import com.machine.service.scm.product.dao.IScmSpuDao;
import com.machine.service.scm.product.dao.mapper.entity.ScmProductEntity;
import com.machine.service.scm.product.dao.mapper.entity.ScmSkuAttributeValueEntity;
import com.machine.service.scm.product.dao.mapper.entity.ScmSkuEntity;
import com.machine.service.scm.product.dao.mapper.entity.ScmSkuMediaEntity;
import com.machine.service.scm.product.dao.mapper.entity.ScmSpuEntity;
import com.machine.service.scm.product.service.IScmSkuService;
import com.machine.starter.obs.operateLog.AttachmentOperationLogPublisher;
import com.machine.starter.obs.tool.AttachmentExpireTimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ScmSkuServiceImpl implements IScmSkuService {

    @Autowired
    private IScmSkuDao skuDao;

    @Autowired
    private IScmSkuAttributeValueDao skuAttributeValueDao;

    @Autowired
    private IScmSkuMediaDao skuMediaDao;

    @Autowired
    private IScmSkuSnDao skuSnDao;

    @Autowired
    private IScmProductDao productDao;

    @Autowired
    private IScmProductAttributeValueDao productAttributeValueDao;

    @Autowired
    private IScmSpuAttributeValueDao spuAttributeValueDao;

    @Autowired
    private IScmSpuDao spuDao;

    @Autowired
    private IScmAttributeDao attributeDao;

    @Autowired
    private IScmAttributeValueDao attributeValueDao;

    @Autowired
    private IScmBackCategoryAttributeRelationDao backCategoryAttributeRelationDao;

    @Autowired
    private IScmBackCategoryDao backCategoryDao;

    @Autowired
    private IDataAttachmentClient attachmentClient;

    @Autowired
    private IDataAttachmentVersionClient attachmentVersionClient;

    @Autowired
    private AttachmentOperationLogPublisher attachmentOperationLogPublisher;

    @Override
    public List<ScmSkuOutputDto> listByProductId(IdRequest request) {
        List<ScmSkuEntity> entityList = skuDao.listByProductId(request.getId());
        if (CollectionUtil.isEmpty(entityList)) {
            return List.of();
        }
        return entityList.stream()
                .map(this::buildSkuOutput)
                .collect(Collectors.toList());
    }

    @Override
    public ScmSkuOutputDto getById(IdRequest request) {
        ScmSkuEntity entity = skuDao.getById(request.getId());
        if (null == entity) {
            return null;
        }
        ScmSkuOutputDto outputDto = buildSkuOutput(entity);
        // 关键属性在 SPU 维度、一般属性在商品维度，SKU 详情一并返回便于展示
        ScmProductEntity product = productDao.getById(entity.getProductId());
        if (null != product) {
            outputDto.setProductCode(product.getCode());
            outputDto.setProductName(product.getName());
        }
        if (null != product && StrUtil.isNotBlank(product.getSpuId())) {
            outputDto.setKeyAttributeList(spuAttributeValueDao.listBySpuId(product.getSpuId()).stream()
                    .map(item -> {
                        ScmAttributeValueItemDto dto = new ScmAttributeValueItemDto();
                        dto.setAttributeId(item.getAttributeId());
                        dto.setAttributeValueId(item.getAttributeValueId());
                        return dto;
                    })
                    .collect(Collectors.toList()));
        }
        outputDto.setGeneralAttributeList(productAttributeValueDao.listByProductId(entity.getProductId()).stream()
                .map(item -> {
                    ScmAttributeValueItemDto dto = new ScmAttributeValueItemDto();
                    dto.setAttributeId(item.getAttributeId());
                    dto.setAttributeValueId(item.getAttributeValueId());
                    return dto;
                })
                .collect(Collectors.toList()));
        return outputDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCreate(ScmSkuBatchCreateInputDto inputDto) {
        ScmProductEntity product = getProductOrThrow(inputDto.getProductId());
        validateProductSkuEditable(product);
        ScmSpuEntity spu = getSpuOrThrow(product.getSpuId());

        Set<String> codeSet = new HashSet<>();
        Set<String> specSignSet = new HashSet<>();
        for (ScmSkuItemDto item : inputDto.getSkuList()) {
            String code = StrUtil.trim(item.getCode());
            if (!codeSet.add(code)) {
                throw new ScmBusinessException("scm.sku.batchCreate.codeRepeat", "SKU编码重复");
            }
            if (skuDao.countByProductIdAndCode(product.getId(), code) > 0) {
                throw new ScmBusinessException("scm.sku.batchCreate.codeExists", "SKU编码已存在");
            }
            validateAttributeValueList(spu.getCategoryId(), item.getAttributeValueList());
            String specSign = buildSpecSign(item.getAttributeValueList());
            if (!specSignSet.add(specSign)) {
                throw new ScmBusinessException("scm.sku.batchCreate.specSignRepeat", "销售属性组合重复");
            }
            if (skuDao.countByProductIdAndSpecSign(product.getId(), specSign) > 0) {
                throw new ScmBusinessException("scm.sku.batchCreate.specSignExists", "销售属性组合已存在");
            }

            ScmSkuEntity entity = new ScmSkuEntity();
            entity.setProductId(product.getId());
            entity.setCode(code);
            entity.setName(StrUtil.blankToDefault(item.getName(), product.getName()));
            entity.setBarcode(StrUtil.nullToEmpty(item.getBarcode()));
            entity.setSpecSign(specSign);
            entity.setSalePrice(item.getSalePrice());
            entity.setMarketPrice(item.getMarketPrice());
            entity.setCostPrice(item.getCostPrice());
            entity.setWeight(item.getWeight());
            entity.setVolume(item.getVolume());
            entity.setStatus(null == item.getStatus() ? StatusEnum.ENABLE : item.getStatus());
            entity.setSort(null == item.getSort() ? 0L : item.getSort());

            String skuId = skuDao.insert(entity);
            saveAttributeValueList(skuId, item.getAttributeValueList());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdate(ScmSkuBatchUpdateInputDto inputDto) {
        ScmProductEntity product = getProductOrThrow(inputDto.getProductId());
        validateProductSkuEditable(product);
        ScmSpuEntity spu = getSpuOrThrow(product.getSpuId());

        Set<String> codeSet = new HashSet<>();
        Set<String> specSignSet = new HashSet<>();
        for (ScmSkuItemDto item : inputDto.getSkuList()) {
            if (StrUtil.isBlank(item.getId())) {
                throw new ScmBusinessException("scm.sku.batchUpdate.idBlank", "SKU ID不能为空");
            }
            ScmSkuEntity oldEntity = skuDao.getById(item.getId());
            if (null == oldEntity || !product.getId().equals(oldEntity.getProductId())) {
                throw new ScmBusinessException("scm.sku.batchUpdate.notExists", "SKU不存在或不属于该商品");
            }

            String code = StrUtil.trim(item.getCode());
            if (!codeSet.add(code)) {
                throw new ScmBusinessException("scm.sku.batchUpdate.codeRepeat", "SKU编码重复");
            }
            ScmSkuEntity entityByCode = skuDao.getByProductIdAndCode(product.getId(), code);
            if (null != entityByCode && !entityByCode.getId().equals(oldEntity.getId())) {
                throw new ScmBusinessException("scm.sku.batchUpdate.codeExists", "SKU编码已存在");
            }

            // 传了销售属性才重算规格标识，不传表示不改
            String specSign = oldEntity.getSpecSign();
            boolean attributeChanged = null != item.getAttributeValueList();
            if (attributeChanged) {
                validateAttributeValueList(spu.getCategoryId(), item.getAttributeValueList());
                specSign = buildSpecSign(item.getAttributeValueList());
                if (!specSignSet.add(specSign)) {
                    throw new ScmBusinessException("scm.sku.batchUpdate.specSignRepeat", "销售属性组合重复");
                }
                ScmSkuEntity entityBySpecSign = skuDao.getByProductIdAndSpecSign(product.getId(), specSign);
                if (null != entityBySpecSign && !entityBySpecSign.getId().equals(oldEntity.getId())) {
                    throw new ScmBusinessException("scm.sku.batchUpdate.specSignExists", "销售属性组合已存在");
                }
            }

            ScmSkuEntity entity = new ScmSkuEntity();
            entity.setId(oldEntity.getId());
            entity.setCode(code);
            entity.setName(StrUtil.isBlank(item.getName()) ? null : item.getName());
            entity.setBarcode(item.getBarcode());
            entity.setSpecSign(specSign);
            entity.setSalePrice(item.getSalePrice());
            entity.setMarketPrice(item.getMarketPrice());
            entity.setCostPrice(item.getCostPrice());
            entity.setWeight(item.getWeight());
            entity.setVolume(item.getVolume());
            entity.setStatus(item.getStatus());
            entity.setSort(item.getSort());
            skuDao.update(entity);

            if (attributeChanged) {
                skuAttributeValueDao.deleteBySkuId(oldEntity.getId());
                saveAttributeValueList(oldEntity.getId(), item.getAttributeValueList());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMedia(ScmSkuUpdateMediaInputDto inputDto) {
        ScmSkuEntity sku = getSkuOrThrow(inputDto.getSkuId());
        ScmProductEntity product = getProductOrThrow(sku.getProductId());
        validateProductSkuEditable(product);

        Map<String, ScmSkuMediaEntity> existingMediaMap = skuMediaDao.listBySkuId(sku.getId()).stream()
                .collect(Collectors.toMap(ScmSkuMediaEntity::getAttachmentGroup, item -> item, (a, b) -> a));
        validateMediaList(inputDto.getMediaList(), existingMediaMap);
        // 媒体为增量语义：不传分组不改动，空集合清空，非空集合以传入的完整文件ID为准
        if (CollectionUtil.isEmpty(inputDto.getMediaList())) {
            return;
        }
        for (ScmMediaFileItemDto item : inputDto.getMediaList()) {
            ScmSkuMediaEntity existingMedia = existingMediaMap.get(item.getAttachmentGroup());
            if (CollectionUtil.isEmpty(item.getFileTempList())) {
                if (null != existingMedia) {
                    skuMediaDao.deleteById(existingMedia.getId());
                }
                continue;
            }
            if (null != existingMedia) {
                updateAttachmentVersion(sku.getId(), item, existingMedia.getAttachmentId());
                continue;
            }
            String attachmentId = createAttachment(sku.getId(), item);
            ScmSkuMediaEntity entity = new ScmSkuMediaEntity();
            entity.setSkuId(sku.getId());
            entity.setAttachmentId(attachmentId);
            entity.setAttachmentGroup(item.getAttachmentGroup());
            skuMediaDao.insert(entity);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(ScmSkuUpdateStatusInputDto inputDto) {
        ScmSkuEntity sku = getSkuOrThrow(inputDto.getSkuId());
        if (inputDto.getStatus() == sku.getStatus()) {
            return;
        }
        ScmSkuEntity entity = new ScmSkuEntity();
        entity.setId(sku.getId());
        entity.setStatus(inputDto.getStatus());
        skuDao.update(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(ScmSkuBatchDeleteInputDto inputDto) {
        ScmProductEntity product = getProductOrThrow(inputDto.getProductId());
        if (PceAuditStatusEnum.PENDING == product.getAuditStatus()) {
            throw new ScmBusinessException("scm.sku.batchDelete.auditing", "商品审核中，不允许删除SKU");
        }
        if (ScmProductSaleStatusEnum.ON_SALE == product.getSaleStatus()) {
            throw new ScmBusinessException("scm.sku.batchDelete.onSale", "商品在售时不允许删除SKU，请先下架");
        }

        for (String skuId : inputDto.getSkuIdList()) {
            ScmSkuEntity sku = skuDao.getById(skuId);
            if (null == sku) {
                continue;
            }
            if (!product.getId().equals(sku.getProductId())) {
                throw new ScmBusinessException("scm.sku.batchDelete.notBelong", "SKU不属于该商品");
            }
            skuAttributeValueDao.deleteBySkuId(sku.getId());
            skuMediaDao.deleteBySkuId(sku.getId());
            skuSnDao.deleteBySkuId(sku.getId());
            skuDao.deleteById(sku.getId());
        }
    }

    @Override
    public PageResponse<ScmSkuListOutputDto> selectPage(ScmSkuQueryPageInputDto inputDto) {
        IPage<ScmSkuEntity> page = skuDao.selectPage(inputDto);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<ScmSkuListOutputDto> records = page.getRecords().stream()
                .map(item -> JSONUtil.toBean(JSONUtil.toJsonStr(item), ScmSkuListOutputDto.class))
                .collect(Collectors.toList());
        fillProductInfo(records);
        return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    /** 分页只返回SKU，商品编码/名称按商品ID批量补全 */
    private void fillProductInfo(List<ScmSkuListOutputDto> records) {
        Set<String> productIdSet = records.stream()
                .map(ScmSkuListOutputDto::getProductId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        if (productIdSet.isEmpty()) {
            return;
        }
        Map<String, ScmProductEntity> productMap = productDao.listByIdSet(productIdSet).stream()
                .collect(Collectors.toMap(ScmProductEntity::getId, item -> item, (a, b) -> a));
        for (ScmSkuListOutputDto record : records) {
            ScmProductEntity product = productMap.get(record.getProductId());
            if (null != product) {
                record.setProductCode(product.getCode());
                record.setProductName(product.getName());
            }
        }
    }

    private ScmSkuOutputDto buildSkuOutput(ScmSkuEntity entity) {
        ScmSkuOutputDto outputDto = JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmSkuOutputDto.class);
        outputDto.setAttributeValueList(skuAttributeValueDao.listBySkuId(entity.getId()).stream()
                .map(item -> {
                    ScmAttributeValueItemDto dto = new ScmAttributeValueItemDto();
                    dto.setAttributeId(item.getAttributeId());
                    dto.setAttributeValueId(item.getAttributeValueId());
                    return dto;
                })
                .collect(Collectors.toList()));
        outputDto.setMediaList(skuMediaDao.listBySkuId(entity.getId()).stream()
                .map(item -> {
                    ScmMediaItemDto media = new ScmMediaItemDto();
                    media.setAttachmentId(item.getAttachmentId());
                    media.setAttachmentGroup(item.getAttachmentGroup());
                    return media;
                })
                .collect(Collectors.toList()));
        return outputDto;
    }

    private ScmProductEntity getProductOrThrow(String productId) {
        ScmProductEntity product = productDao.getById(productId);
        if (null == product) {
            throw new ScmBusinessException("scm.sku.validate.productNotExists", "商品不存在");
        }
        return product;
    }

    private ScmSpuEntity getSpuOrThrow(String spuId) {
        ScmSpuEntity spu = spuDao.getById(spuId);
        if (null == spu) {
            throw new ScmBusinessException("scm.sku.validate.spuNotExists", "SPU不存在");
        }
        return spu;
    }

    private ScmSkuEntity getSkuOrThrow(String skuId) {
        ScmSkuEntity sku = skuDao.getById(skuId);
        if (null == sku) {
            throw new ScmBusinessException("scm.sku.validate.notExists", "SKU不存在");
        }
        return sku;
    }

    private void validateProductSkuEditable(ScmProductEntity product) {
        if (PceAuditStatusEnum.PENDING == product.getAuditStatus()) {
            throw new ScmBusinessException("scm.sku.validate.auditing", "商品审核中，不允许维护SKU");
        }
    }

    /**
     * SKU 销售属性值组合：属性必须为销售属性且已绑定商品类目
     */
    private void validateAttributeValueList(String categoryId, List<ScmAttributeValueItemDto> attributeValueList) {
        if (CollectionUtil.isEmpty(attributeValueList)) {
            return;
        }
        Set<String> attributeIdSet = attributeValueList.stream()
                .map(ScmAttributeValueItemDto::getAttributeId)
                .collect(Collectors.toSet());
        if (attributeIdSet.size() != attributeValueList.size()) {
            throw new ScmBusinessException("scm.sku.validate.attributeRepeat", "同一销售属性不能重复录入");
        }

        List<ScmAttributeEntity> attributeList = attributeDao.listByIdSet(attributeIdSet);
        if (CollectionUtil.isEmpty(attributeList) || attributeList.size() != attributeIdSet.size()) {
            throw new ScmBusinessException("scm.sku.validate.attributeNotExists", "属性不存在");
        }
        for (ScmAttributeEntity attribute : attributeList) {
            if (ScmAttributeTypeEnum.SALE != attribute.getAttributeType()) {
                throw new ScmBusinessException("scm.sku.validate.attributeTypeInvalid", "SKU属性只能录入销售属性");
            }
        }

        Set<String> categoryPathIdSet = new HashSet<>();
        String currentCategoryId = categoryId;
        while (StrUtil.isNotBlank(currentCategoryId) && categoryPathIdSet.add(currentCategoryId)) {
            ScmBackCategoryEntity category = backCategoryDao.getById(currentCategoryId);
            if (null == category) {
                break;
            }
            currentCategoryId = category.getParentId();
        }
        Set<String> boundAttributeIdSet = backCategoryAttributeRelationDao
                .listByBackCategoryIdSet(categoryPathIdSet).stream()
                .map(ScmBackCategoryAttributeRelationEntity::getAttributeId)
                .collect(Collectors.toSet());
        for (String attributeId : attributeIdSet) {
            if (!boundAttributeIdSet.contains(attributeId)) {
                throw new ScmBusinessException("scm.sku.validate.attributeNotBound", "属性未绑定该类目");
            }
        }

        for (ScmAttributeValueItemDto item : attributeValueList) {
            ScmAttributeValueEntity value = attributeValueDao.getById(item.getAttributeValueId());
            if (null == value || !item.getAttributeId().equals(value.getAttributeId())) {
                throw new ScmBusinessException("scm.sku.validate.attributeValueNotExists", "属性值不存在");
            }
        }
    }

    /**
     * 规格标识：按属性ID排序拼接「属性:属性值」后取 SHA-256，固定 64 位对应 spec_sign 列；
     * 无销售属性的默认 SKU 返回空串，仍参与唯一性校验。
     */
    private String buildSpecSign(List<ScmAttributeValueItemDto> attributeValueList) {
        if (CollectionUtil.isEmpty(attributeValueList)) {
            return StrUtil.EMPTY;
        }
        String specSign = attributeValueList.stream()
                .sorted(Comparator.comparing(ScmAttributeValueItemDto::getAttributeId))
                .map(item -> item.getAttributeId() + ":" + item.getAttributeValueId())
                .collect(Collectors.joining(","));
        return DigestUtil.sha256Hex(specSign);
    }

    private void saveAttributeValueList(String skuId, List<ScmAttributeValueItemDto> attributeValueList) {
        if (CollectionUtil.isEmpty(attributeValueList)) {
            return;
        }
        // sort 值大的排序靠前，保持入参顺序
        long sort = attributeValueList.size();
        for (ScmAttributeValueItemDto item : attributeValueList) {
            ScmSkuAttributeValueEntity entity = new ScmSkuAttributeValueEntity();
            entity.setSkuId(skuId);
            entity.setAttributeId(item.getAttributeId());
            entity.setAttributeValueId(item.getAttributeValueId());
            entity.setSort(sort--);
            skuAttributeValueDao.insert(entity);
        }
    }

    private void validateMediaList(List<ScmMediaFileItemDto> mediaList,
                                   Map<String, ScmSkuMediaEntity> existingMediaMap) {
        if (CollectionUtil.isEmpty(mediaList)) {
            return;
        }
        Set<String> supportedGroupSet = Arrays.stream(ScmSkuAttachmentGroupEnum.values())
                .map(Enum::name)
                .collect(Collectors.toSet());
        Set<String> groupSet = new HashSet<>();
        for (ScmMediaFileItemDto item : mediaList) {
            String attachmentGroup = item.getAttachmentGroup();
            if (StrUtil.isBlank(attachmentGroup)) {
                throw new ScmBusinessException("scm.sku.validate.mediaGroupBlank", "媒体分组不能为空");
            }
            if (!supportedGroupSet.contains(attachmentGroup)) {
                throw new ScmBusinessException("scm.sku.validate.mediaGroupNotSupported", "媒体分组不支持");
            }
            if (!groupSet.add(attachmentGroup)) {
                throw new ScmBusinessException("scm.sku.validate.mediaGroupRepeat", "媒体分组不能重复");
            }
            if (StrUtil.isNotBlank(item.getAttachmentId())) {
                ScmSkuMediaEntity existingMedia = existingMediaMap.get(attachmentGroup);
                if (null == existingMedia || !item.getAttachmentId().equals(existingMedia.getAttachmentId())) {
                    throw new ScmBusinessException("scm.sku.validate.mediaAttachmentInvalid",
                            "媒体附件不属于该SKU");
                }
            }
        }
    }

    private String createAttachment(String skuId, ScmMediaFileItemDto item) {
        // 附件可能已存在（唯一键：实体+实体Id+分组）,生成新版本而不是重复创建
        DataAttachmentUkRequest ukRequest = new DataAttachmentUkRequest();
        ukRequest.setEntity(ModuleEntityEnum.SCM_SKU);
        ukRequest.setEntityId(skuId);
        ukRequest.setAttachmentGroup(item.getAttachmentGroup());
        DataAttachmentDetailOutputDto existAttachment = attachmentClient.detailByUk(ukRequest);
        if (null != existAttachment) {
            updateAttachmentVersion(skuId, item, existAttachment.getId());
            return existAttachment.getId();
        }

        DataAttachmentCreateInputDto inputDto = new DataAttachmentCreateInputDto();
        inputDto.setEntity(ModuleEntityEnum.SCM_SKU);
        inputDto.setEntityId(skuId);
        inputDto.setAttachmentGroup(item.getAttachmentGroup());
        inputDto.setExpireTime(AttachmentExpireTimeUtil.permanent());
        inputDto.setChangeDesc("新增SKU媒体");
        inputDto.setFileTempList(buildFileTempList(item.getFileTempList()));
        String attachmentId = attachmentClient.create(inputDto);

        attachmentOperationLogPublisher.publish(attachmentId, DataAttachmentOperationTypeEnum.UPLOAD,
                OperateSourceEnum.ADMIN_APP, ModuleEnum.SCM);
        return attachmentId;
    }

    private void updateAttachmentVersion(String skuId, ScmMediaFileItemDto item, String attachmentId) {
        DataAttachmentVersionUpdateInputDto inputDto = new DataAttachmentVersionUpdateInputDto();
        inputDto.setEntity(ModuleEntityEnum.SCM_SKU);
        inputDto.setEntityId(skuId);
        inputDto.setAttachmentGroup(item.getAttachmentGroup());
        inputDto.setChangeDesc("修改SKU媒体");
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
}
