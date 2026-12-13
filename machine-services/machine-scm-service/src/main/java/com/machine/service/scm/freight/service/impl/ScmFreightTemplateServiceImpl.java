package com.machine.service.scm.freight.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.scm.freight.dto.ScmFreightRuleItemDto;
import com.machine.client.scm.freight.dto.ScmFreightRuleOutputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateCreateInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateQueryListInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateQueryPageInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateSetDefaultInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateUpdateInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateUpdateStatusInputDto;
import com.machine.client.scm.freight.dto.output.ScmFreightTemplateDetailOutputDto;
import com.machine.client.scm.freight.dto.output.ScmFreightTemplateListOutputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightChargeTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightCombineTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightFitTypeEnum;
import com.machine.sdk.base.exception.scm.ScmBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.scm.freight.dao.IScmFreightTemplateDao;
import com.machine.service.scm.freight.dao.IScmFreightTemplateRuleAreaDao;
import com.machine.service.scm.freight.dao.IScmFreightTemplateRuleDao;
import com.machine.service.scm.freight.dao.mapper.entity.ScmFreightTemplateEntity;
import com.machine.service.scm.freight.dao.mapper.entity.ScmFreightTemplateRuleAreaEntity;
import com.machine.service.scm.freight.dao.mapper.entity.ScmFreightTemplateRuleEntity;
import com.machine.service.scm.freight.service.IScmFreightTemplateService;
import com.machine.service.scm.product.dao.IScmProductDao;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ScmFreightTemplateServiceImpl implements IScmFreightTemplateService {

    @Autowired
    private IScmFreightTemplateDao freightTemplateDao;

    @Autowired
    private IScmFreightTemplateRuleDao freightTemplateRuleDao;

    @Autowired
    private IScmFreightTemplateRuleAreaDao freightTemplateRuleAreaDao;

    @Autowired
    private IScmProductDao productDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(ScmFreightTemplateCreateInputDto inputDto) {
        if (StrUtil.isBlank(inputDto.getMerchantId())) {
            throw new ScmBusinessException("scm.freight.template.create.merchantNotExists", "商家不能为空");
        }
        if (StrUtil.isBlank(inputDto.getName())) {
            throw new ScmBusinessException("scm.freight.template.create.nameBlank", "模板名称不能为空");
        }
        if (null != freightTemplateDao.getByMerchantIdAndName(inputDto.getMerchantId(), inputDto.getName())) {
            throw new ScmBusinessException("scm.freight.template.create.nameExists", "该商家下模板名称已存在");
        }
        validateRules(inputDto.getRuleList());

        ScmFreightTemplateEntity entity = toEntity(inputDto);
        entity.setId(null);
        entity.setStatus(StatusEnum.DISABLE);
        entity.setDefaultFlag(false);
        if (null == entity.getSort()) {
            entity.setSort(0L);
        }

        String templateId = freightTemplateDao.insert(entity);
        saveRules(templateId, inputDto.getRuleList());
        return templateId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(IdRequest request) {
        ScmFreightTemplateEntity entity = freightTemplateDao.getById(request.getId());
        if (null == entity) {
            return;
        }
        if (productDao.countByFreightTemplateId(entity.getId()) > 0) {
            throw new ScmBusinessException("scm.freight.template.delete.boundProduct", "运费模板已被商品使用，不能删除");
        }
        deleteRules(entity.getId());
        freightTemplateDao.deleteById(entity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ScmFreightTemplateUpdateInputDto inputDto) {
        ScmFreightTemplateEntity oldEntity = freightTemplateDao.getById(inputDto.getId());
        if (null == oldEntity) {
            throw new ScmBusinessException("scm.freight.template.update.notExists", "运费模板不存在");
        }
        if (StrUtil.isBlank(inputDto.getName())) {
            throw new ScmBusinessException("scm.freight.template.update.nameBlank", "模板名称不能为空");
        }
        ScmFreightTemplateEntity entityByName =
                freightTemplateDao.getByMerchantIdAndName(oldEntity.getMerchantId(), inputDto.getName());
        if (null != entityByName && !entityByName.getId().equals(oldEntity.getId())) {
            throw new ScmBusinessException("scm.freight.template.update.nameExists", "该商家下模板名称已存在");
        }
        validateRules(inputDto.getRuleList());

        ScmFreightTemplateEntity entity = toEntity(inputDto);
        entity.setId(oldEntity.getId());
        entity.setMerchantId(oldEntity.getMerchantId());
        freightTemplateDao.update(entity);

        deleteRules(oldEntity.getId());
        saveRules(oldEntity.getId(), inputDto.getRuleList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(ScmFreightTemplateUpdateStatusInputDto inputDto) {
        ScmFreightTemplateEntity entity = freightTemplateDao.getById(inputDto.getId());
        if (null == entity) {
            throw new ScmBusinessException("scm.freight.template.updateStatus.notExists", "运费模板不存在");
        }
        if (null == inputDto.getStatus()) {
            throw new ScmBusinessException("scm.freight.template.updateStatus.statusBlank", "状态不能为空");
        }
        ScmFreightTemplateEntity updateEntity = new ScmFreightTemplateEntity();
        updateEntity.setId(entity.getId());
        updateEntity.setStatus(inputDto.getStatus());
        freightTemplateDao.update(updateEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(ScmFreightTemplateSetDefaultInputDto inputDto) {
        ScmFreightTemplateEntity entity = freightTemplateDao.getById(inputDto.getId());
        if (null == entity) {
            throw new ScmBusinessException("scm.freight.template.setDefault.notExists", "运费模板不存在");
        }
        freightTemplateDao.clearDefaultFlag(entity.getMerchantId());
        ScmFreightTemplateEntity updateEntity = new ScmFreightTemplateEntity();
        updateEntity.setId(entity.getId());
        updateEntity.setDefaultFlag(true);
        freightTemplateDao.update(updateEntity);
    }

    @Override
    public ScmFreightTemplateDetailOutputDto getById(IdRequest request) {
        ScmFreightTemplateEntity entity = freightTemplateDao.getById(request.getId());
        if (null == entity) {
            return null;
        }
        ScmFreightTemplateDetailOutputDto outputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmFreightTemplateDetailOutputDto.class);
        outputDto.setChargeType(toEnum(entity.getChargeType(), ScmFreightChargeTypeEnum.class));
        outputDto.setFitType(toEnum(entity.getFitType(), ScmFreightFitTypeEnum.class));
        outputDto.setCombineType(toEnum(entity.getCombineType(), ScmFreightCombineTypeEnum.class));
        outputDto.setRuleList(listRules(entity.getId()));
        return outputDto;
    }

    @Override
    public List<ScmFreightTemplateListOutputDto> listSimple(ScmFreightTemplateQueryListInputDto inputDto) {
        List<ScmFreightTemplateEntity> entityList = freightTemplateDao.listByMerchantId(inputDto.getMerchantId());
        if (CollectionUtil.isEmpty(entityList)) {
            return List.of();
        }
        List<ScmFreightTemplateListOutputDto> result = entityList.stream()
                .filter(item -> null == inputDto.getStatus() || inputDto.getStatus() == item.getStatus())
                .map(this::toListOutputDto)
                .collect(Collectors.toList());
        return result;
    }

    @Override
    public PageResponse<ScmFreightTemplateListOutputDto> selectPage(ScmFreightTemplateQueryPageInputDto inputDto) {
        IPage<ScmFreightTemplateEntity> page = freightTemplateDao.selectPage(inputDto);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<ScmFreightTemplateListOutputDto> records = page.getRecords().stream()
                .map(this::toListOutputDto)
                .collect(Collectors.toList());
        return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    private ScmFreightTemplateEntity toEntity(Object inputDto) {
        ScmFreightTemplateEntity entity = JSONUtil.toBean(JSONUtil.toJsonStr(inputDto), ScmFreightTemplateEntity.class);
        entity.setChargeType(enumName(entity.getChargeType()));
        entity.setFitType(enumName(entity.getFitType()));
        entity.setCombineType(enumName(entity.getCombineType()));
        return entity;
    }

    private String enumName(Object value) {
        return null == value ? null : value.toString();
    }

    private <E extends Enum<E>> E toEnum(String name, Class<E> enumClass) {
        return StrUtil.isBlank(name) ? null : Enum.valueOf(enumClass, name);
    }

    private ScmFreightTemplateListOutputDto toListOutputDto(ScmFreightTemplateEntity entity) {
        ScmFreightTemplateListOutputDto outputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmFreightTemplateListOutputDto.class);
        outputDto.setChargeType(toEnum(entity.getChargeType(), ScmFreightChargeTypeEnum.class));
        outputDto.setFitType(toEnum(entity.getFitType(), ScmFreightFitTypeEnum.class));
        outputDto.setCombineType(toEnum(entity.getCombineType(), ScmFreightCombineTypeEnum.class));
        return outputDto;
    }

    private List<ScmFreightRuleOutputDto> listRules(String templateId) {
        List<ScmFreightTemplateRuleEntity> ruleList = freightTemplateRuleDao.listByTemplateId(templateId);
        if (CollectionUtil.isEmpty(ruleList)) {
            return List.of();
        }
        List<ScmFreightRuleOutputDto> result = new ArrayList<>();
        for (ScmFreightTemplateRuleEntity rule : ruleList) {
            ScmFreightRuleOutputDto ruleOutputDto =
                    JSONUtil.toBean(JSONUtil.toJsonStr(rule), ScmFreightRuleOutputDto.class);
            List<ScmFreightTemplateRuleAreaEntity> areaList = freightTemplateRuleAreaDao.listByRuleId(rule.getId());
            if (CollectionUtil.isNotEmpty(areaList)) {
                ruleOutputDto.setAreaIdList(areaList.stream()
                        .map(ScmFreightTemplateRuleAreaEntity::getAreaId)
                        .collect(Collectors.toList()));
            } else {
                ruleOutputDto.setAreaIdList(List.of());
            }
            result.add(ruleOutputDto);
        }
        return result;
    }

    private void saveRules(String templateId, List<ScmFreightRuleItemDto> ruleList) {
        long index = 0L;
        for (ScmFreightRuleItemDto item : ruleList) {
            ScmFreightTemplateRuleEntity ruleEntity = new ScmFreightTemplateRuleEntity();
            ruleEntity.setTemplateId(templateId);
            ruleEntity.setName(item.getName());
            ruleEntity.setFirstUnit(item.getFirstUnit());
            ruleEntity.setFirstFee(item.getFirstFee());
            ruleEntity.setAdditionalUnit(item.getAdditionalUnit());
            ruleEntity.setAdditionalFee(item.getAdditionalFee());
            ruleEntity.setSort(null == item.getSort() ? index : item.getSort());
            ruleEntity.setFeatures(item.getFeatures());
            String ruleId = freightTemplateRuleDao.insert(ruleEntity);

            for (String areaId : item.getAreaIdList()) {
                ScmFreightTemplateRuleAreaEntity areaEntity = new ScmFreightTemplateRuleAreaEntity();
                areaEntity.setRuleId(ruleId);
                areaEntity.setAreaId(areaId);
                freightTemplateRuleAreaDao.insert(areaEntity);
            }
            index++;
        }
    }

    private void deleteRules(String templateId) {
        List<ScmFreightTemplateRuleEntity> ruleList = freightTemplateRuleDao.listByTemplateId(templateId);
        if (CollectionUtil.isEmpty(ruleList)) {
            return;
        }
        for (ScmFreightTemplateRuleEntity rule : ruleList) {
            freightTemplateRuleAreaDao.deleteByRuleId(rule.getId());
        }
        freightTemplateRuleDao.deleteByTemplateId(templateId);
    }

    private void validateRules(List<ScmFreightRuleItemDto> ruleList) {
        if (CollectionUtil.isEmpty(ruleList)) {
            throw new ScmBusinessException("scm.freight.template.validate.rulesEmpty", "至少配置一条运费规则");
        }
        Set<String> areaIdSet = new HashSet<>();
        for (ScmFreightRuleItemDto rule : ruleList) {
            if (StrUtil.isBlank(rule.getName())) {
                throw new ScmBusinessException("scm.freight.template.validate.ruleNameBlank", "规则名称不能为空");
            }
            validateUnitAndFee(rule.getFirstUnit(), rule.getFirstFee(), "首件/首重/首体积");
            validateUnitAndFee(rule.getAdditionalUnit(), rule.getAdditionalFee(), "续件/续重/续体积");
            if (CollectionUtil.isEmpty(rule.getAreaIdList())) {
                throw new ScmBusinessException("scm.freight.template.validate.areaEmpty", "规则必须指定地区");
            }
            for (String areaId : rule.getAreaIdList()) {
                if (StrUtil.isBlank(areaId) || areaId.length() > 32) {
                    throw new ScmBusinessException("scm.freight.template.validate.areaInvalid", "地区ID不合法");
                }
                if (!areaIdSet.add(areaId)) {
                    throw new ScmBusinessException("scm.freight.template.validate.areaRepeat", "同一地区不能重复配置运费");
                }
            }
        }
    }

    private void validateUnitAndFee(BigDecimal unit, BigDecimal fee, String label) {
        if (null == unit || unit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ScmBusinessException("scm.freight.template.validate.unitInvalid", label + "数量必须大于0");
        }
        if (null == fee || fee.compareTo(BigDecimal.ZERO) < 0) {
            throw new ScmBusinessException("scm.freight.template.validate.feeInvalid", label + "费用不能小于0");
        }
    }
}
