package com.machine.service.scm.attribute.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.client.scm.attribute.dto.ScmAttributeValueBackCategoryItemDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueBatchAddBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueBatchRemoveBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueCreateInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueQueryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueQueryLeafBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueUpdateBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueUpdateInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueUpdateCodeInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueUpdateStatusInputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeValueDetailOutputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeValueListOutputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeValueSimpleListOutputDto;
import com.machine.client.scm.category.dto.output.ScmBackCategoryTreeSimpleOutputDto;
import com.machine.sdk.base.exception.scm.ScmBusinessException;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.tool.TreeUtil;
import com.machine.service.scm.attribute.dao.IScmAttributeDao;
import com.machine.service.scm.attribute.dao.IScmAttributeValueDao;
import com.machine.service.scm.attribute.dao.IScmAttributeValueRelationDao;
import com.machine.service.scm.attribute.dao.IScmBackCategoryAttributeRelationDao;
import com.machine.service.scm.attribute.dao.IScmBackCategoryAttributeValueRelationDao;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmAttributeEntity;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmAttributeValueEntity;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmBackCategoryAttributeValueRelationEntity;
import com.machine.service.scm.attribute.service.IScmAttributeValueService;
import com.machine.service.scm.product.dao.IScmProductAttributeValueDao;
import com.machine.service.scm.product.dao.IScmSkuAttributeValueDao;
import com.machine.service.scm.product.dao.IScmSpuAttributeValueDao;
import com.machine.starter.redis.cache.scm.RedisScmBackCategoryCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ScmAttributeValueServiceImpl implements IScmAttributeValueService {

    @Autowired
    private IScmAttributeDao attributeDao;

    @Autowired
    private IScmAttributeValueDao attributeValueDao;

    @Autowired
    private IScmAttributeValueRelationDao attributeValueRelationDao;

    @Autowired
    private IScmBackCategoryAttributeRelationDao backCategoryAttributeRelationDao;

    @Autowired
    private IScmBackCategoryAttributeValueRelationDao backCategoryAttributeValueRelationDao;

    @Autowired
    private IScmSpuAttributeValueDao spuAttributeValueDao;

    @Autowired
    private IScmProductAttributeValueDao productAttributeValueDao;

    @Autowired
    private IScmSkuAttributeValueDao skuAttributeValueDao;

    @Autowired
    private RedisScmBackCategoryCache cacheScmBackCategory;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(ScmAttributeValueCreateInputDto inputDto) {
        validateAttributeExists(inputDto.getAttributeId());
        if (attributeValueDao.countByAttributeIdAndCode(inputDto.getAttributeId(), inputDto.getCode()) > 0) {
            throw new ScmBusinessException("scm.attributeValue.service.create.codeAlreadyExists", "属性值编码已经存在");
        }
        if (attributeValueDao.countByAttributeIdAndName(inputDto.getAttributeId(), inputDto.getName()) > 0) {
            throw new ScmBusinessException("scm.attributeValue.service.create.nameAlreadyExists", "属性值名称已经存在");
        }
        ScmAttributeValueEntity entity = JSONUtil.toBean(JSONUtil.toJsonStr(inputDto), ScmAttributeValueEntity.class);
        entity.setStatus(StatusEnum.ENABLE);
        return attributeValueDao.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteById(IdRequest request) {
        ScmAttributeValueEntity entity = attributeValueDao.getById(request.getId());
        if (entity == null) {
            return 0;
        }
        if (StatusEnum.ENABLE.equals(entity.getStatus())) {
            throw new ScmBusinessException("scm.attributeValue.service.delete.enableStatus", "启用状态不能删除");
        }
        if (backCategoryAttributeValueRelationDao.countByAttributeValueId(request.getId()) > 0) {
            throw new ScmBusinessException(
                    "scm.attributeValue.service.delete.boundBackCategory", "属性值已关联后台分类，不能删除");
        }
        if (spuAttributeValueDao.countByAttributeValueId(request.getId()) > 0) {
            throw new ScmBusinessException(
                    "scm.attributeValue.service.delete.boundSpu", "属性值已被SPU使用，不能删除");
        }
        if (productAttributeValueDao.countByAttributeValueId(request.getId()) > 0) {
            throw new ScmBusinessException(
                    "scm.attributeValue.service.delete.boundProduct", "属性值已被商品使用，不能删除");
        }
        if (skuAttributeValueDao.countByAttributeValueId(request.getId()) > 0) {
            throw new ScmBusinessException(
                    "scm.attributeValue.service.delete.boundSku", "属性值已被SKU使用，不能删除");
        }
        if (attributeValueRelationDao.countByParentValueId(request.getId()) > 0) {
            throw new ScmBusinessException("scm.attributeValue.service.delete.boundChildAttribute", "属性值已关联子属性，不能删除");
        }
        return attributeValueDao.deleteById(request.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(ScmAttributeValueUpdateInputDto inputDto) {
        ScmAttributeValueEntity entityById = attributeValueDao.getById(inputDto.getId());
        if (entityById == null) {
            throw new ScmBusinessException("scm.attributeValue.service.update.notExists", "属性值不存在");
        }
        ScmAttributeValueEntity entityByName = attributeValueDao.getByAttributeIdAndName(
                entityById.getAttributeId(), inputDto.getName());
        if (entityByName != null && !entityByName.getId().equals(inputDto.getId())) {
            throw new ScmBusinessException("scm.attributeValue.service.update.nameAlreadyExists", "属性值名称已经存在");
        }
        ScmAttributeValueEntity entity = JSONUtil.toBean(JSONUtil.toJsonStr(inputDto), ScmAttributeValueEntity.class);
        entity.setAttributeId(entityById.getAttributeId());
        return attributeValueDao.update(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateStatus(ScmAttributeValueUpdateStatusInputDto inputDto) {
        ScmAttributeValueEntity entityById = attributeValueDao.getById(inputDto.getId());
        if (entityById == null) {
            throw new ScmBusinessException("scm.attributeValue.service.updateStatus.notExists", "属性值不存在");
        }
        if (inputDto.getStatus().equals(entityById.getStatus())) {
            return 0;
        }
        ScmAttributeValueEntity entity = new ScmAttributeValueEntity();
        entity.setId(inputDto.getId());
        entity.setStatus(inputDto.getStatus());
        return attributeValueDao.update(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateCode(ScmAttributeValueUpdateCodeInputDto inputDto) {
        ScmAttributeValueEntity entityById = attributeValueDao.getById(inputDto.getId());
        if (entityById == null) {
            throw new ScmBusinessException("scm.attributeValue.service.updateCode.notExists", "属性值不存在");
        }
        if (entityById.getCode().equals(inputDto.getCode())) {
            return 0;
        }
        ScmAttributeValueEntity entityByCode = attributeValueDao.getByAttributeIdAndCode(
                entityById.getAttributeId(), inputDto.getCode());
        if (entityByCode != null && !entityByCode.getId().equals(inputDto.getId())) {
            throw new ScmBusinessException("scm.attributeValue.service.updateCode.codeAlreadyExists", "属性值编码已经存在");
        }
        ScmAttributeValueEntity entity = new ScmAttributeValueEntity();
        entity.setId(inputDto.getId());
        entity.setCode(inputDto.getCode());
        return attributeValueDao.update(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateBackCategory(ScmAttributeValueUpdateBackCategoryInputDto inputDto) {
        ScmAttributeValueEntity entityById = attributeValueDao.getById(inputDto.getId());
        if (entityById == null) {
            throw new ScmBusinessException("scm.attributeValue.service.updateBackCategory.notExists", "属性值不存在");
        }

        Map<String, ScmAttributeValueBackCategoryItemDto> itemMap = validateBackCategoryItemList(
                inputDto.getBackCategoryItemList(), "scm.attributeValue.service.updateBackCategory");

        // 全量替换该属性值关联的后台分类
        backCategoryAttributeValueRelationDao.deleteByAttributeValueId(inputDto.getId());
        if (CollectionUtil.isNotEmpty(itemMap)) {
            List<ScmBackCategoryAttributeValueRelationEntity> entityList = new ArrayList<>(itemMap.size());
            appendRelationEntityList(entityList, entityById.getAttributeId(), inputDto.getId(), itemMap.values());
            backCategoryAttributeValueRelationDao.batchInsert(entityList);
        }
        return itemMap.size();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchAddBackCategory(ScmAttributeValueBatchAddBackCategoryInputDto inputDto) {
        List<String> attributeValueIdList = normalizeAttributeValueIdList(inputDto.getAttributeValueIdList());
        List<ScmAttributeValueEntity> attributeValueList = validateAttributeValueList(attributeValueIdList);
        Map<String, ScmAttributeValueBackCategoryItemDto> itemMap = validateBackCategoryItemList(
                inputDto.getBackCategoryItemList(), "scm.attributeValue.service.batchAddBackCategory");
        if (CollectionUtil.isEmpty(itemMap)) {
            return 0;
        }

        // 已存在的关系保留原配置，只补充缺失的关联
        Map<String, Set<String>> existCategoryIdMap = new HashMap<>();
        for (ScmBackCategoryAttributeValueRelationEntity entity : backCategoryAttributeValueRelationDao
                .listByAttributeValueIdSet(new HashSet<>(attributeValueIdList))) {
            existCategoryIdMap
                    .computeIfAbsent(entity.getAttributeValueId(), key -> new HashSet<>())
                    .add(entity.getBackCategoryId());
        }

        // 追加后同一属性值下仍不能出现父子分类
        Set<String> allBackCategoryIdSet = new HashSet<>(itemMap.keySet());
        existCategoryIdMap.values().forEach(allBackCategoryIdSet::addAll);
        Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> parentNodeListMap =
                getBackCategoryParentNodeListMap(allBackCategoryIdSet);

        List<ScmBackCategoryAttributeValueRelationEntity> entityList = new ArrayList<>(
                attributeValueList.size() * itemMap.size());
        for (ScmAttributeValueEntity attributeValue : attributeValueList) {
            Set<String> existCategoryIdSet = existCategoryIdMap.getOrDefault(attributeValue.getId(), Set.of());
            List<ScmAttributeValueBackCategoryItemDto> addItemList = new ArrayList<>(itemMap.size());
            for (ScmAttributeValueBackCategoryItemDto item : itemMap.values()) {
                if (existCategoryIdSet.contains(item.getBackCategoryId())) {
                    continue;
                }
                boolean overlap = existCategoryIdSet.stream()
                        .anyMatch(existCategoryId -> isSamePath(
                                item.getBackCategoryId(), existCategoryId, parentNodeListMap));
                if (overlap) {
                    throw new ScmBusinessException(
                            "scm.attributeValue.service.batchAddBackCategory.backCategoryOverlap",
                            "追加的后台分类与属性值已关联的分类不能存在父子关系");
                }
                addItemList.add(item);
            }
            if (CollectionUtil.isEmpty(addItemList)) {
                continue;
            }
            appendRelationEntityList(entityList, attributeValue.getAttributeId(), attributeValue.getId(), addItemList);
        }
        if (CollectionUtil.isNotEmpty(entityList)) {
            backCategoryAttributeValueRelationDao.batchInsert(entityList);
        }
        return entityList.size();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchRemoveBackCategory(ScmAttributeValueBatchRemoveBackCategoryInputDto inputDto) {
        List<String> attributeValueIdList = normalizeAttributeValueIdList(inputDto.getAttributeValueIdList());
        validateAttributeValueList(attributeValueIdList);

        Set<String> backCategoryIdSet = new LinkedHashSet<>();
        for (String backCategoryId : inputDto.getBackCategoryIdList()) {
            if (StrUtil.isBlank(backCategoryId)) {
                throw new ScmBusinessException(
                        "scm.attributeValue.service.batchRemoveBackCategory.backCategoryIdBlank", "后台分类ID不能为空");
            }
            backCategoryIdSet.add(backCategoryId.trim());
        }
        if (CollectionUtil.isEmpty(backCategoryIdSet)) {
            return 0;
        }
        validateBackCategoryExists(backCategoryIdSet);
        return backCategoryAttributeValueRelationDao.deleteByAttributeValueIdSetAndBackCategoryIdSet(
                attributeValueIdList, backCategoryIdSet);
    }

    @Override
    public ScmAttributeValueDetailOutputDto getById(IdRequest request) {
        ScmAttributeValueEntity entity = attributeValueDao.getById(request.getId());
        if (entity == null) {
            return null;
        }
        return JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmAttributeValueDetailOutputDto.class);
    }

    /**
     * 属性值列表查询：编码/名称/实际值模糊匹配，后台分类命中「该分类及其上下级分类」。
     */
    @Override
    public List<ScmAttributeValueListOutputDto> listByCondition(ScmAttributeValueQueryInputDto inputDto) {
        // 属性值可关联任意层级的后台分类：
        // 1、选中父分类时可命中其下各级分类关联的属性值（子树）；
        // 2、属性值关联在父分类时，选中子分类同样可以命中（祖先链路）。
        Set<String> backCategoryIdIn = null;
        if (CollectionUtil.isNotEmpty(inputDto.getBackCategoryIdSet())) {
            backCategoryIdIn = new HashSet<>();
            backCategoryIdIn.addAll(cacheScmBackCategory.recursionSubIdSet(inputDto.getBackCategoryIdSet()));
            backCategoryIdIn.addAll(cacheScmBackCategory.recursionParentIdSet(inputDto.getBackCategoryIdSet()));
            if (CollectionUtil.isEmpty(backCategoryIdIn)) {
                return List.of();
            }
        }
        return attributeValueDao.listByCondition(inputDto, backCategoryIdIn).stream()
                .map(entity -> JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmAttributeValueListOutputDto.class))
                .collect(Collectors.toList());
    }

    /**
     * 查询叶子节点某属性的属性值：
     * 1、属性未绑定任何后台分类时，直接返回该属性下的全部属性值；
     * 2、属性已绑定后台分类时，取叶子节点及其所有父级节点关联的属性值；
     * 3、同一属性值按「距离叶子越近优先级越高」去重，排序取命中的关联排序。
     */
    @Override
    public List<ScmAttributeValueSimpleListOutputDto> listByLeafBackCategory(
            ScmAttributeValueQueryLeafBackCategoryInputDto inputDto) {
        if (StrUtil.isBlank(inputDto.getAttributeId()) || StrUtil.isBlank(inputDto.getBackCategoryId())) {
            return List.of();
        }
        // 属性未绑定任何后台分类，无需按类目链路过滤
        if (backCategoryAttributeRelationDao.countByAttributeId(inputDto.getAttributeId()) <= 0) {
            return listSimpleByAttributeId(inputDto.getAttributeId());
        }
        List<ScmBackCategoryTreeSimpleOutputDto> nodeList =
                TreeUtil.getParentNodeList(cacheScmBackCategory.treeSimple(), inputDto.getBackCategoryId());
        if (CollectionUtil.isEmpty(nodeList)) {
            return List.of();
        }

        // 节点在祖先链路中的层级：0 为根节点，越接近叶子层级越大
        Map<String, Integer> levelMap = new HashMap<>(nodeList.size());
        for (int i = 0; i < nodeList.size(); i++) {
            levelMap.put(nodeList.get(i).getId(), i);
        }

        // 叶子及其父级类目关联的属性值
        Map<String, ScmBackCategoryAttributeValueRelationEntity> nearestRelationMap = new HashMap<>();
        for (ScmBackCategoryAttributeValueRelationEntity relation : backCategoryAttributeValueRelationDao
                .listByAttributeIdAndBackCategoryIdSet(inputDto.getAttributeId(), levelMap.keySet())) {
            ScmBackCategoryAttributeValueRelationEntity exist =
                    nearestRelationMap.get(relation.getAttributeValueId());
            if (null == exist || isNearerRelation(relation, exist, levelMap)) {
                nearestRelationMap.put(relation.getAttributeValueId(), relation);
            }
        }

        Map<String, ScmAttributeValueEntity> matchedMap = new LinkedHashMap<>();
        Map<String, Long> effectiveSortMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(nearestRelationMap)) {
            for (ScmAttributeValueEntity value : attributeValueDao.listByIdSet(nearestRelationMap.keySet())) {
                ScmBackCategoryAttributeValueRelationEntity relation = nearestRelationMap.get(value.getId());
                matchedMap.put(value.getId(), value);
                effectiveSortMap.put(value.getId(), null == relation.getSort() ? 0L : relation.getSort());
            }
        }

        if (matchedMap.isEmpty()) {
            return List.of();
        }

        List<ScmAttributeValueEntity> resultList = new ArrayList<>(matchedMap.values());
        resultList.sort(Comparator
                .comparingLong((ScmAttributeValueEntity value) -> effectiveSortMap.getOrDefault(value.getId(), 0L))
                .reversed()
                .thenComparing(Comparator.comparingLong(
                        (ScmAttributeValueEntity value) -> null == value.getSort() ? 0L : value.getSort()).reversed())
                .thenComparing(ScmAttributeValueEntity::getCode, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(ScmAttributeValueEntity::getId, Comparator.nullsLast(Comparator.naturalOrder())));

        return resultList.stream()
                .map(entity -> JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmAttributeValueSimpleListOutputDto.class))
                .collect(Collectors.toList());
    }

    private List<ScmAttributeValueSimpleListOutputDto> listSimpleByAttributeId(String attributeId) {
        return attributeValueDao.listByAttributeId(attributeId).stream()
                .map(entity -> JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmAttributeValueSimpleListOutputDto.class))
                .collect(Collectors.toList());
    }

    /**
     * 后台分类去重，并校验存在性与父子重叠
     */
    private Map<String, ScmAttributeValueBackCategoryItemDto> validateBackCategoryItemList(
            List<ScmAttributeValueBackCategoryItemDto> itemList, String errorCodePrefix) {
        List<ScmAttributeValueBackCategoryItemDto> safeItemList =
                CollectionUtil.isEmpty(itemList) ? List.of() : itemList;

        Map<String, ScmAttributeValueBackCategoryItemDto> itemMap = new LinkedHashMap<>(safeItemList.size());
        for (ScmAttributeValueBackCategoryItemDto item : safeItemList) {
            if (StrUtil.isBlank(item.getBackCategoryId())) {
                continue;
            }
            if (itemMap.put(item.getBackCategoryId(), item) != null) {
                throw new ScmBusinessException(errorCodePrefix + ".backCategoryRepeat", "后台分类不能重复");
            }
        }
        if (CollectionUtil.isEmpty(itemMap)) {
            return itemMap;
        }

        Set<String> backCategoryIdSet = itemMap.keySet();
        Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> parentNodeListMap =
                getBackCategoryParentNodeListMap(backCategoryIdSet);
        for (String backCategoryId : backCategoryIdSet) {
            List<ScmBackCategoryTreeSimpleOutputDto> parentNodeList = parentNodeListMap.get(backCategoryId);
            if (CollectionUtil.isEmpty(parentNodeList)) {
                throw new ScmBusinessException(errorCodePrefix + ".backCategoryNotExists", "后台分类不存在");
            }
            boolean overlap = parentNodeList.stream()
                    .map(ScmBackCategoryTreeSimpleOutputDto::getId)
                    .anyMatch(id -> !id.equals(backCategoryId) && backCategoryIdSet.contains(id));
            if (overlap) {
                throw new ScmBusinessException(
                        errorCodePrefix + ".backCategoryOverlap", "关联的后台分类不能存在父子关系");
            }
        }
        return itemMap;
    }

    private void validateBackCategoryExists(Set<String> backCategoryIdSet) {
        Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> parentNodeListMap =
                getBackCategoryParentNodeListMap(backCategoryIdSet);
        for (String backCategoryId : backCategoryIdSet) {
            if (CollectionUtil.isEmpty(parentNodeListMap.get(backCategoryId))) {
                throw new ScmBusinessException("scm.attributeValue.service.batchRemoveBackCategory.backCategoryNotExists", "后台分类不存在");
            }
        }
    }

    private Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> getBackCategoryParentNodeListMap(
            Set<String> backCategoryIdSet) {
        ScmBackCategoryTreeSimpleOutputDto tree = cacheScmBackCategory.treeSimple();
        return TreeUtil.getParentNodeListMap(tree, backCategoryIdSet);
    }

    private List<String> normalizeAttributeValueIdList(List<String> attributeValueIdList) {
        if (CollectionUtil.isEmpty(attributeValueIdList)) {
            throw new ScmBusinessException(
                    "scm.attributeValue.service.batch.attributeValueIdListEmpty", "属性值ID列表不能为空");
        }
        Set<String> attributeValueIdSet = new LinkedHashSet<>(attributeValueIdList.size());
        for (String attributeValueId : attributeValueIdList) {
            if (StrUtil.isBlank(attributeValueId)) {
                throw new ScmBusinessException(
                        "scm.attributeValue.service.batch.attributeValueIdBlank", "属性值ID不能为空");
            }
            attributeValueIdSet.add(attributeValueId.trim());
        }
        return new ArrayList<>(attributeValueIdSet);
    }

    private List<ScmAttributeValueEntity> validateAttributeValueList(List<String> attributeValueIdList) {
        List<ScmAttributeValueEntity> attributeValueList = attributeValueDao.listByIdSet(attributeValueIdList);
        if (attributeValueList.size() != attributeValueIdList.size()) {
            throw new ScmBusinessException(
                    "scm.attributeValue.service.batch.attributeValueNotExists", "属性值不存在");
        }
        Set<String> attributeIdSet = attributeValueList.stream()
                .map(ScmAttributeValueEntity::getAttributeId)
                .collect(Collectors.toSet());
        if (attributeIdSet.size() > 1) {
            throw new ScmBusinessException(
                    "scm.attributeValue.service.batch.attributeValueNotSameAttribute", "属性值必须属于同一属性");
        }
        return attributeValueList;
    }

    private void appendRelationEntityList(List<ScmBackCategoryAttributeValueRelationEntity> entityList,
                                          String attributeId, String attributeValueId,
                                          Collection<ScmAttributeValueBackCategoryItemDto> itemList) {
        for (ScmAttributeValueBackCategoryItemDto item : itemList) {
            ScmBackCategoryAttributeValueRelationEntity relationEntity =
                    new ScmBackCategoryAttributeValueRelationEntity();
            relationEntity.setBackCategoryId(item.getBackCategoryId());
            relationEntity.setAttributeId(attributeId);
            relationEntity.setAttributeValueId(attributeValueId);
            relationEntity.setSort(null == item.getSort() ? 0L : item.getSort());
            relationEntity.setFeatures(item.getFeatures());
            entityList.add(relationEntity);
        }
    }

    private boolean isNearerRelation(ScmBackCategoryAttributeValueRelationEntity candidate,
                                     ScmBackCategoryAttributeValueRelationEntity current,
                                     Map<String, Integer> levelMap) {
        int candidateLevel = levelMap.getOrDefault(candidate.getBackCategoryId(), 0);
        int currentLevel = levelMap.getOrDefault(current.getBackCategoryId(), 0);
        if (candidateLevel != currentLevel) {
            return candidateLevel > currentLevel;
        }
        long candidateSort = null == candidate.getSort() ? 0L : candidate.getSort();
        long currentSort = null == current.getSort() ? 0L : current.getSort();
        return candidateSort > currentSort;
    }

    private boolean isSamePath(String firstId, String secondId,
                               Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> parentNodeListMap) {
        if (firstId.equals(secondId)) {
            return true;
        }
        return containsNodeId(parentNodeListMap.get(firstId), secondId)
                || containsNodeId(parentNodeListMap.get(secondId), firstId);
    }

    private boolean containsNodeId(List<ScmBackCategoryTreeSimpleOutputDto> nodeList, String nodeId) {
        return CollectionUtil.isNotEmpty(nodeList)
                && nodeList.stream().map(ScmBackCategoryTreeSimpleOutputDto::getId).anyMatch(nodeId::equals);
    }

    private void validateAttributeExists(String attributeId) {
        ScmAttributeEntity attribute = attributeDao.getById(attributeId);
        if (attribute == null) {
            throw new ScmBusinessException("scm.attributeValue.service.attributeNotExists", "属性不存在");
        }
    }
}
