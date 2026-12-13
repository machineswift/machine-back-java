package com.machine.service.scm.attribute.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.data.leaf.IDataLeaf4ScmCodeClient;
import com.machine.client.scm.attribute.dto.ScmAttributeAttributeGroupItemDto;
import com.machine.client.scm.attribute.dto.ScmAttributeBackCategoryItemDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeCreateInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeQueryLeafBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeQueryPageInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeUpdateAttributeGroupInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeUpdateBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeUpdateCodeInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeUpdateInputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeDetailOutputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeLeafBackCategoryOutputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeListOutputDto;
import com.machine.client.scm.category.dto.output.ScmBackCategoryTreeSimpleOutputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.exception.scm.ScmBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.sdk.base.tool.TreeUtil;
import com.machine.service.scm.attribute.dao.IScmBackCategoryAttributeGroupRelationDao;
import com.machine.service.scm.attribute.dao.IScmBackCategoryAttributeRelationDao;
import com.machine.service.scm.attribute.dao.IScmBackCategoryAttributeValueRelationDao;
import com.machine.service.scm.attribute.dao.IScmAttributeDao;
import com.machine.service.scm.attribute.dao.IScmAttributeGroupDao;
import com.machine.service.scm.attribute.dao.IScmAttributeGroupAttributeRelationDao;
import com.machine.service.scm.attribute.dao.IScmAttributeValueDao;
import com.machine.service.scm.attribute.dao.IScmAttributeValueRelationDao;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmAttributeEntity;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmAttributeGroupAttributeRelationEntity;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmAttributeGroupEntity;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmBackCategoryAttributeGroupRelationEntity;
import com.machine.service.scm.attribute.dao.mapper.entity.ScmBackCategoryAttributeRelationEntity;
import com.machine.service.scm.attribute.service.IScmAttributeService;
import com.machine.service.scm.product.dao.IScmProductAttributeValueDao;
import com.machine.service.scm.product.dao.IScmSkuAttributeValueDao;
import com.machine.service.scm.product.dao.IScmSpuAttributeValueDao;
import com.machine.starter.redis.cache.scm.RedisScmBackCategoryCache;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ScmAttributeServiceImpl implements IScmAttributeService {

    @Autowired
    private IScmAttributeDao attributeDao;

    @Autowired
    private IScmAttributeValueDao attributeValueDao;

    @Autowired
    private IScmBackCategoryAttributeRelationDao backCategoryAttributeRelationDao;

    @Autowired
    private IScmBackCategoryAttributeGroupRelationDao backCategoryAttributeGroupRelationDao;

    @Autowired
    private IScmAttributeGroupAttributeRelationDao attributeGroupAttributeRelationDao;

    @Autowired
    private IScmAttributeGroupDao attributeGroupDao;

    @Autowired
    private IScmAttributeValueRelationDao attributeValueRelationDao;

    @Autowired
    private IScmBackCategoryAttributeValueRelationDao backCategoryAttributeValueRelationDao;

    @Autowired
    private IScmSpuAttributeValueDao spuAttributeValueDao;

    @Autowired
    private IScmProductAttributeValueDao productAttributeValueDao;

    @Autowired
    private IScmSkuAttributeValueDao skuAttributeValueDao;

    @Autowired
    private IDataLeaf4ScmCodeClient leaf4ScmCodeClient;

    @Autowired
    private RedisScmBackCategoryCache cacheScmBackCategory;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(ScmAttributeCreateInputDto inputDto) {
        ScmAttributeEntity entity = JSONUtil.toBean(JSONUtil.toJsonStr(inputDto), ScmAttributeEntity.class);
        // 编码由数据服务统一生成
        entity.setCode(leaf4ScmCodeClient.attributeCode());
        return attributeDao.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteById(IdRequest request) {
        ScmAttributeEntity entityById = attributeDao.getById(request.getId());
        if (entityById == null) {
            return 0;
        }
        if (backCategoryAttributeRelationDao.countByAttributeId(request.getId()) > 0) {
            throw new ScmBusinessException("scm.attribute.service.delete.boundCategory", "属性已绑定后台类目，不能删除");
        }
        if (attributeGroupAttributeRelationDao.countByAttributeId(request.getId()) > 0) {
            throw new ScmBusinessException("scm.attribute.service.delete.boundGroup", "属性已加入属性分组，不能删除");
        }
        if (attributeValueDao.countByAttributeId(request.getId()) > 0) {
            throw new ScmBusinessException("scm.attribute.service.delete.hasAttributeValue", "属性下存在属性值，不能删除");
        }
        if (backCategoryAttributeValueRelationDao.countByAttributeId(request.getId()) > 0) {
            throw new ScmBusinessException(
                    "scm.attribute.service.delete.boundCategoryAttributeValue", "属性已关联后台类目属性值，不能删除");
        }
        if (spuAttributeValueDao.countByAttributeId(request.getId()) > 0) {
            throw new ScmBusinessException("scm.attribute.service.delete.boundSpu", "属性已被SPU使用，不能删除");
        }
        if (productAttributeValueDao.countByAttributeId(request.getId()) > 0) {
            throw new ScmBusinessException("scm.attribute.service.delete.boundProduct", "属性已被商品使用，不能删除");
        }
        if (skuAttributeValueDao.countByAttributeId(request.getId()) > 0) {
            throw new ScmBusinessException("scm.attribute.service.delete.boundSku", "属性已被SKU使用，不能删除");
        }

        // 属性值驱动关系需先清理（child_attribute_id 外键为 RESTRICT）
        attributeValueRelationDao.deleteByChildAttributeId(request.getId());
        return attributeDao.deleteById(request.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(ScmAttributeUpdateInputDto inputDto) {
        ScmAttributeEntity entityById = attributeDao.getById(inputDto.getId());
        if (entityById == null) {
            throw new ScmBusinessException("scm.attribute.service.update.notExists", "属性不存在");
        }
        if (attributeDao.countByNameExcludeId(inputDto.getName(), inputDto.getId()) > 0) {
            throw new ScmBusinessException("scm.attribute.service.update.nameAlreadyExists", "名称已经存在");
        }
        ScmAttributeEntity entity = JSONUtil.toBean(JSONUtil.toJsonStr(inputDto), ScmAttributeEntity.class);
        return attributeDao.update(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateCode(ScmAttributeUpdateCodeInputDto inputDto) {
        ScmAttributeEntity entityById = attributeDao.getById(inputDto.getId());
        if (entityById == null) {
            throw new ScmBusinessException("scm.attribute.service.updateCode.notExists", "属性不存在");
        }
        if (entityById.getCode().equals(inputDto.getCode())) {
            return 0;
        }
        ScmAttributeEntity entityByCode = attributeDao.getByCode(inputDto.getCode());
        if (entityByCode != null && !entityByCode.getId().equals(inputDto.getId())) {
            throw new ScmBusinessException("scm.attribute.service.updateCode.codeAlreadyExists", "编码已经存在");
        }

        ScmAttributeEntity entity = new ScmAttributeEntity();
        entity.setId(inputDto.getId());
        entity.setCode(inputDto.getCode());
        return attributeDao.update(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateAttributeGroup(ScmAttributeUpdateAttributeGroupInputDto inputDto) {
        ScmAttributeEntity entityById = attributeDao.getById(inputDto.getId());
        if (entityById == null) {
            throw new ScmBusinessException("scm.attribute.service.updateAttributeGroup.notExists", "属性不存在");
        }

        List<ScmAttributeAttributeGroupItemDto> itemList =
                CollectionUtil.isEmpty(inputDto.getAttributeGroupItemList()) ? List.of() : inputDto.getAttributeGroupItemList();

        // 属性分组去重（同时得到分组ID集合）
        Map<String, ScmAttributeAttributeGroupItemDto> itemMap = new LinkedHashMap<>(itemList.size());
        for (ScmAttributeAttributeGroupItemDto item : itemList) {
            if (StrUtil.isBlank(item.getGroupId())) {
                continue;
            }
            if (itemMap.put(item.getGroupId(), item) != null) {
                throw new ScmBusinessException(
                        "scm.attribute.service.updateAttributeGroup.groupRepeat", "属性分组不能重复");
            }
        }

        // 校验属性分组存在
        if (CollectionUtil.isNotEmpty(itemMap)
                && attributeGroupDao.listByIdSet(itemMap.keySet()).size() != itemMap.size()) {
            throw new ScmBusinessException(
                    "scm.attribute.service.updateAttributeGroup.groupNotExists", "属性分组不存在");
        }

        // 全量替换该属性关联的属性分组
        attributeGroupAttributeRelationDao.deleteByAttributeId(inputDto.getId());
        if (CollectionUtil.isNotEmpty(itemMap)) {
            List<ScmAttributeGroupAttributeRelationEntity> entityList = new ArrayList<>(itemMap.size());
            for (ScmAttributeAttributeGroupItemDto item : itemMap.values()) {
                ScmAttributeGroupAttributeRelationEntity relationEntity = new ScmAttributeGroupAttributeRelationEntity();
                relationEntity.setAttributeId(inputDto.getId());
                relationEntity.setGroupId(item.getGroupId());
                relationEntity.setRequiredFlag(item.getRequiredFlag());
                relationEntity.setDisplayFlag(item.getDisplayFlag());
                relationEntity.setSearchableFlag(item.getSearchableFlag());
                relationEntity.setSort(item.getSort());
                relationEntity.setFeatures(item.getFeatures());
                entityList.add(relationEntity);
            }
            attributeGroupAttributeRelationDao.batchInsert(entityList);
        }
        return itemMap.size();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateBackCategory(ScmAttributeUpdateBackCategoryInputDto inputDto) {
        ScmAttributeEntity entityById = attributeDao.getById(inputDto.getId());
        if (entityById == null) {
            throw new ScmBusinessException("scm.attribute.service.updateBackCategory.notExists", "属性不存在");
        }

        List<ScmAttributeBackCategoryItemDto> itemList =
                CollectionUtil.isEmpty(inputDto.getBackCategoryItemList()) ? List.of() : inputDto.getBackCategoryItemList();

        // 后台分类去重（同时得到分类ID集合）
        Map<String, ScmAttributeBackCategoryItemDto> itemMap = new LinkedHashMap<>(itemList.size());
        for (ScmAttributeBackCategoryItemDto item : itemList) {
            if (StrUtil.isBlank(item.getBackCategoryId())) {
                continue;
            }
            if (itemMap.put(item.getBackCategoryId(), item) != null) {
                throw new ScmBusinessException(
                        "scm.attribute.service.updateBackCategory.backCategoryRepeat", "后台分类不能重复");
            }
        }
        Set<String> backCategoryIdSet = itemMap.keySet();

        // 校验后台分类存在，且同一属性的关联分类之间不能存在父子（含自身）关系
        if (CollectionUtil.isNotEmpty(backCategoryIdSet)) {
            ScmBackCategoryTreeSimpleOutputDto tree = cacheScmBackCategory.treeSimple();
            Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> parentNodeListMap =
                    TreeUtil.getParentNodeListMap(tree, backCategoryIdSet);
            for (String backCategoryId : backCategoryIdSet) {
                List<ScmBackCategoryTreeSimpleOutputDto> parentNodeList = parentNodeListMap.get(backCategoryId);
                if (CollectionUtil.isEmpty(parentNodeList)) {
                    throw new ScmBusinessException(
                            "scm.attribute.service.updateBackCategory.backCategoryNotExists", "后台分类不存在");
                }
                boolean overlap = parentNodeList.stream()
                        .map(ScmBackCategoryTreeSimpleOutputDto::getId)
                        .anyMatch(id -> !id.equals(backCategoryId) && backCategoryIdSet.contains(id));
                if (overlap) {
                    throw new ScmBusinessException(
                            "scm.attribute.service.updateBackCategory.backCategoryOverlap",
                            "关联的后台分类不能存在父子关系");
                }
            }
        }

        // 全量替换该属性关联的后台分类
        backCategoryAttributeRelationDao.deleteByAttributeId(inputDto.getId());
        if (CollectionUtil.isNotEmpty(itemMap)) {
            List<ScmBackCategoryAttributeRelationEntity> entityList = new ArrayList<>(itemMap.size());
            for (ScmAttributeBackCategoryItemDto item : itemMap.values()) {
                ScmBackCategoryAttributeRelationEntity relationEntity =
                        new ScmBackCategoryAttributeRelationEntity();
                relationEntity.setAttributeId(inputDto.getId());
                relationEntity.setBackCategoryId(item.getBackCategoryId());
                relationEntity.setRequiredFlag(item.getRequiredFlag());
                relationEntity.setDisplayFlag(item.getDisplayFlag());
                relationEntity.setSearchableFlag(item.getSearchableFlag());
                relationEntity.setSort(item.getSort());
                relationEntity.setFeatures(item.getFeatures());
                entityList.add(relationEntity);
            }
            backCategoryAttributeRelationDao.batchInsert(entityList);
        }
        return itemMap.size();
    }

    @Override
    public ScmAttributeDetailOutputDto getById(IdRequest request) {
        ScmAttributeEntity entity = attributeDao.getById(request.getId());
        if (entity == null) {
            return null;
        }
        return JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmAttributeDetailOutputDto.class);
    }

    @Override
    public List<ScmAttributeListOutputDto> listAll() {
        return attributeDao.listAll().stream()
                .map(entity -> JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmAttributeListOutputDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<ScmAttributeListOutputDto> listByIdSet(IdSetRequest request) {
        if (CollectionUtil.isEmpty(request.getIdSet())) {
            return List.of();
        }
        return attributeDao.listByIdSet(request.getIdSet()).stream()
                .map(entity -> JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmAttributeListOutputDto.class))
                .collect(Collectors.toList());
    }

    /**
     * 查询叶子节点关联的属性：
     * 1、叶子节点及其所有父级节点直接关联的属性；
     * 2、叶子节点及其所有父级节点关联的启用状态属性分组下的属性；
     * 3、同一属性按「距离叶子越近优先级越高，同层级下直接关联优先于属性分组关联」去重，即子节点关联的数据覆盖父节点；
     * 4、属性分组关联的属性，必填/展示/可搜索取「分组在此类目下的配置」与「组内属性配置」的同时生效值。
     */
    @Override
    public List<ScmAttributeLeafBackCategoryOutputDto> listByLeafBackCategory(
            ScmAttributeQueryLeafBackCategoryInputDto inputDto) {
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

        List<AttributeRelationCandidate> candidateList = new ArrayList<>();
        collectDirectCandidate(levelMap.keySet(), levelMap, candidateList);
        collectGroupCandidate(levelMap.keySet(), levelMap, candidateList);
        if (CollectionUtil.isEmpty(candidateList)) {
            return List.of();
        }

        candidateList.sort(Comparator
                .comparingInt(AttributeRelationCandidate::getLevel).reversed()
                .thenComparing(AttributeRelationCandidate::isDirect, Comparator.reverseOrder())
                .thenComparing(AttributeRelationCandidate::getSort,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(AttributeRelationCandidate::getAttributeId,
                        Comparator.nullsLast(Comparator.naturalOrder())));

        Map<String, AttributeRelationCandidate> candidateMap = new LinkedHashMap<>(candidateList.size());
        for (AttributeRelationCandidate candidate : candidateList) {
            candidateMap.putIfAbsent(candidate.getAttributeId(), candidate);
        }

        Map<String, ScmAttributeEntity> attributeMap = attributeDao.listByIdSet(candidateMap.keySet()).stream()
                .collect(Collectors.toMap(ScmAttributeEntity::getId, entity -> entity, (exist, replace) -> exist));

        List<ScmAttributeLeafBackCategoryOutputDto> resultList = new ArrayList<>(candidateMap.size());
        for (AttributeRelationCandidate candidate : candidateMap.values()) {
            ScmAttributeEntity attribute = attributeMap.get(candidate.getAttributeId());
            if (null == attribute) {
                continue;
            }
            if (null != inputDto.getAttributeType()
                    && !inputDto.getAttributeType().equals(attribute.getAttributeType())) {
                continue;
            }
            resultList.add(toLeafBackCategoryOutputDto(attribute, candidate));
        }

        // sort 值大的排序靠前
        resultList.sort(Comparator
                .comparing(ScmAttributeLeafBackCategoryOutputDto::getSort,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(ScmAttributeLeafBackCategoryOutputDto::getGroupSort,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(ScmAttributeLeafBackCategoryOutputDto::getAttributeId,
                        Comparator.nullsLast(Comparator.naturalOrder())));
        return resultList;
    }

    @Override
    public PageResponse<ScmAttributeListOutputDto> selectPage(ScmAttributeQueryPageInputDto inputDto) {
        Set<String> backCategoryIdIn = null;
        if (CollectionUtil.isNotEmpty(inputDto.getBackCategoryIdSet())) {
            backCategoryIdIn = cacheScmBackCategory.recursionSubIdSet(inputDto.getBackCategoryIdSet());
            if (backCategoryIdIn.isEmpty()) {
                return new PageResponse<>(inputDto.getCurrent(), inputDto.getSize(), 0L);
            }
        }
        Page<ScmAttributeEntity> page = attributeDao.selectPage(inputDto, backCategoryIdIn);
        if (page.getRecords() == null || page.getRecords().isEmpty()) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<ScmAttributeListOutputDto> records = page.getRecords().stream()
                .map(entity -> JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmAttributeListOutputDto.class))
                .collect(Collectors.toList());
        return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    /**
     * 收集后台分类直接关联的属性
     */
    private void collectDirectCandidate(Set<String> backCategoryIdSet,
                                        Map<String, Integer> levelMap,
                                        List<AttributeRelationCandidate> candidateList) {
        List<ScmBackCategoryAttributeRelationEntity> relationList =
                backCategoryAttributeRelationDao.listByBackCategoryIdSet(backCategoryIdSet);
        for (ScmBackCategoryAttributeRelationEntity relation : relationList) {
            if (StrUtil.isBlank(relation.getAttributeId())) {
                continue;
            }
            AttributeRelationCandidate candidate = new AttributeRelationCandidate();
            candidate.setAttributeId(relation.getAttributeId());
            candidate.setBackCategoryId(relation.getBackCategoryId());
            candidate.setLevel(levelMap.getOrDefault(relation.getBackCategoryId(), 0));
            candidate.setDirect(true);
            candidate.setRequiredFlag(relation.getRequiredFlag());
            candidate.setDisplayFlag(relation.getDisplayFlag());
            candidate.setSearchableFlag(relation.getSearchableFlag());
            candidate.setSort(relation.getSort());
            candidate.setFeatures(relation.getFeatures());
            candidateList.add(candidate);
        }
    }

    /**
     * 收集后台分类通过属性分组关联的属性
     */
    private void collectGroupCandidate(Set<String> backCategoryIdSet,
                                       Map<String, Integer> levelMap,
                                       List<AttributeRelationCandidate> candidateList) {
        List<ScmBackCategoryAttributeGroupRelationEntity> groupRelationList =
                backCategoryAttributeGroupRelationDao.listByBackCategoryIdSet(backCategoryIdSet);
        if (CollectionUtil.isEmpty(groupRelationList)) {
            return;
        }
        Set<String> groupIdSet = groupRelationList.stream()
                .map(ScmBackCategoryAttributeGroupRelationEntity::getGroupId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        if (CollectionUtil.isEmpty(groupIdSet)) {
            return;
        }

        // 仅启用状态的属性分组参与继承
        Map<String, ScmAttributeGroupEntity> groupMap = attributeGroupDao.listByIdSet(groupIdSet).stream()
                .filter(group -> StatusEnum.ENABLE.equals(group.getStatus()))
                .collect(Collectors.toMap(ScmAttributeGroupEntity::getId, group -> group, (exist, replace) -> exist));
        if (CollectionUtil.isEmpty(groupMap)) {
            return;
        }
        Map<String, List<ScmAttributeGroupAttributeRelationEntity>> groupAttributeMap =
                attributeGroupAttributeRelationDao.listByGroupIdSet(groupMap.keySet()).stream()
                        .collect(Collectors.groupingBy(ScmAttributeGroupAttributeRelationEntity::getGroupId));

        for (ScmBackCategoryAttributeGroupRelationEntity groupRelation : groupRelationList) {
            ScmAttributeGroupEntity group = groupMap.get(groupRelation.getGroupId());
            List<ScmAttributeGroupAttributeRelationEntity> attributeRelationList =
                    groupAttributeMap.get(groupRelation.getGroupId());
            if (null == group || CollectionUtil.isEmpty(attributeRelationList)) {
                continue;
            }
            for (ScmAttributeGroupAttributeRelationEntity attributeRelation : attributeRelationList) {
                if (StrUtil.isBlank(attributeRelation.getAttributeId())) {
                    continue;
                }
                AttributeRelationCandidate candidate = new AttributeRelationCandidate();
                candidate.setAttributeId(attributeRelation.getAttributeId());
                candidate.setBackCategoryId(groupRelation.getBackCategoryId());
                candidate.setLevel(levelMap.getOrDefault(groupRelation.getBackCategoryId(), 0));
                candidate.setDirect(false);
                candidate.setGroupId(group.getId());
                candidate.setGroupName(group.getName());
                candidate.setGroupSort(groupRelation.getSort());
                // 分组与组内属性同时生效，属性才生效
                candidate.setRequiredFlag(Boolean.TRUE.equals(groupRelation.getRequiredFlag())
                        && Boolean.TRUE.equals(attributeRelation.getRequiredFlag()));
                candidate.setDisplayFlag(Boolean.TRUE.equals(groupRelation.getDisplayFlag())
                        && Boolean.TRUE.equals(attributeRelation.getDisplayFlag()));
                candidate.setSearchableFlag(Boolean.TRUE.equals(groupRelation.getSearchableFlag())
                        && Boolean.TRUE.equals(attributeRelation.getSearchableFlag()));
                candidate.setSort(attributeRelation.getSort());
                candidate.setFeatures(attributeRelation.getFeatures());
                candidateList.add(candidate);
            }
        }
    }

    private ScmAttributeLeafBackCategoryOutputDto toLeafBackCategoryOutputDto(
            ScmAttributeEntity attribute, AttributeRelationCandidate candidate) {
        ScmAttributeLeafBackCategoryOutputDto outputDto = new ScmAttributeLeafBackCategoryOutputDto();
        outputDto.setAttributeId(attribute.getId());
        outputDto.setCode(attribute.getCode());
        outputDto.setName(attribute.getName());
        outputDto.setAttributeType(attribute.getAttributeType());
        outputDto.setInputType(attribute.getInputType());
        outputDto.setMultipleFlag(attribute.getMultipleFlag());
        outputDto.setRequiredFlag(candidate.getRequiredFlag());
        outputDto.setDisplayFlag(candidate.getDisplayFlag());
        outputDto.setSearchableFlag(candidate.getSearchableFlag());
        outputDto.setSort(candidate.getSort());
        outputDto.setFeatures(candidate.getFeatures());
        outputDto.setBackCategoryId(candidate.getBackCategoryId());
        outputDto.setGroupId(candidate.getGroupId());
        outputDto.setGroupName(candidate.getGroupName());
        outputDto.setGroupSort(candidate.getGroupSort());
        return outputDto;
    }

    /**
     * 属性关联候选：用于确定同一属性最终生效的关联配置
     */
    @Data
    @NoArgsConstructor
    private static class AttributeRelationCandidate {

        private String attributeId;

        private String backCategoryId;

        /** 在祖先链路中的层级，越大越接近叶子 */
        private int level;

        /** true：属性直接关联后台分类；false：属性通过属性分组关联后台分类 */
        private boolean direct;

        private Boolean requiredFlag;

        private Boolean displayFlag;

        private Boolean searchableFlag;

        private Long sort;

        private String features;

        private String groupId;

        private String groupName;

        private Long groupSort;
    }
}
