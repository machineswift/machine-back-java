package com.machine.service.data.merchant.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.data.leaf.IDataLeaf4DataCodeClient;
import com.machine.client.data.merchant.dto.input.DataMerchantCreateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantPageInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantUpdateFileInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantUpdateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantUpdateStatusInputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantListOutputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantCooperationStatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantEntryChannelEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSettlementCycleEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSettlementTypeEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.exception.data.DataBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.service.data.merchant.dao.IDataMerchantDao;
import com.machine.service.data.merchant.dao.mapper.entity.DataMerchantEntity;
import com.machine.service.data.merchant.service.IDataMerchantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;


@Slf4j
@Service
public class DataMerchantServiceImpl implements IDataMerchantService {

    @Autowired
    private IDataMerchantDao merchantDao;

    @Autowired
    private IDataLeaf4DataCodeClient leaf4DataCodeClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(DataMerchantCreateInputDto inputDto) {
        if (StrUtil.isBlank(inputDto.getName())) {
            throw new DataBusinessException("data.merchant.service.create.nameRequired", "商家名称不能为空");
        }

        //统一社会信用代码/营业执照号唯一（为空表示个人主体，不做校验）
        if (StrUtil.isNotBlank(inputDto.getLicenseNo())) {
            DataMerchantEntity entityByLicenseNo = merchantDao.getByLicenseNo(inputDto.getLicenseNo());
            if (null != entityByLicenseNo) {
                throw new DataBusinessException("data.merchant.service.create.licenseNoExists", "统一社会信用代码/营业执照号已存在");
            }
        }

        validatePolicy(inputDto.getRegisteredCapital(),
                inputDto.getDepositAmount(),
                inputDto.getCommissionRate(),
                inputDto.getLicenseValidFrom(),
                inputDto.getLicenseValidTo(),
                inputDto.getContractStartTime(),
                inputDto.getContractEndTime());

        DataMerchantEntity insertEntity = JSONUtil.toBean(JSONUtil.toJsonStr(inputDto), DataMerchantEntity.class);
        insertEntity.setId(null);
        //商家编码由号段生成
        insertEntity.setCode(leaf4DataCodeClient.merchantCode());
        //新建默认禁用、待审核、待入驻
        insertEntity.setStatus(StatusEnum.DISABLE);
        insertEntity.setAuditStatus(PceAuditStatusEnum.NOT_SUBMITTED);
        insertEntity.setCooperationStatus(DataMerchantCooperationStatusEnum.PENDING);
        if (null == insertEntity.getEntryChannel()) {
            insertEntity.setEntryChannel(DataMerchantEntryChannelEnum.SELF);
        }
        if (null == insertEntity.getSettlementType()) {
            insertEntity.setSettlementType(DataMerchantSettlementTypeEnum.PLATFORM);
        }
        if (null == insertEntity.getSettlementCycle()) {
            insertEntity.setSettlementCycle(DataMerchantSettlementCycleEnum.T1);
        }

        return merchantDao.insert(insertEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(DataMerchantUpdateInputDto inputDto) {
        DataMerchantEntity entity = merchantDao.getById(inputDto.getId());
        if (null == entity) {
            return 0;
        }

        if (StrUtil.isNotBlank(inputDto.getLicenseNo())) {
            DataMerchantEntity entityByLicenseNo = merchantDao.getByLicenseNo(inputDto.getLicenseNo());
            if (null != entityByLicenseNo && !entityByLicenseNo.getId().equals(entity.getId())) {
                throw new DataBusinessException("data.merchant.service.update.licenseNoExists", "统一社会信用代码/营业执照号已存在");
            }
        }

        validatePolicy(inputDto.getRegisteredCapital(),
                inputDto.getDepositAmount(),
                inputDto.getCommissionRate(),
                inputDto.getLicenseValidFrom(),
                inputDto.getLicenseValidTo(),
                inputDto.getContractStartTime(),
                inputDto.getContractEndTime());

        DataMerchantEntity updateEntity = JSONUtil.toBean(JSONUtil.toJsonStr(inputDto), DataMerchantEntity.class);
        updateEntity.setId(entity.getId());
        return merchantDao.update(updateEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateStatus(DataMerchantUpdateStatusInputDto inputDto) {
        DataMerchantEntity entity = merchantDao.getById(inputDto.getId());
        if (null == entity || entity.getStatus() == inputDto.getStatus()) {
            return 0;
        }

        //启用前必须已通过入驻审核
        if (StatusEnum.ENABLE == inputDto.getStatus()
                && PceAuditStatusEnum.APPROVED != entity.getAuditStatus()) {
            throw new DataBusinessException("data.merchant.service.updateStatus.auditNotApproved", "商家未通过入驻审核，不能启用");
        }

        return merchantDao.updateStatus(inputDto.getId(), inputDto.getStatus());
    }

    @Override
    public DataMerchantDetailOutputDto detail(IdRequest request) {
        DataMerchantEntity entity = merchantDao.getById(request.getId());
        if (null == entity) {
            return null;
        }
        return JSONUtil.toBean(JSONUtil.toJsonStr(entity), DataMerchantDetailOutputDto.class);
    }

    @Override
    public Page<DataMerchantListOutputDto> page(DataMerchantPageInputDto inputDto) {
        Page<DataMerchantEntity> page = merchantDao.selectPage(inputDto);
        Page<DataMerchantListOutputDto> pageResult = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        pageResult.setRecords(JSONUtil.toList(JSONUtil.toJsonStr(page.getRecords()), DataMerchantListOutputDto.class));
        return pageResult;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateFileId(DataMerchantUpdateFileInputDto inputDto) {
        if (null == merchantDao.getById(inputDto.getId())) {
            throw new DataBusinessException("data.merchant.service.updateFileId.merchantNotExists", "商家不存在");
        }
        DataMerchantEntity entity = new DataMerchantEntity();
        entity.setId(inputDto.getId());
        entity.setLicenseAttachmentId(inputDto.getLicenseAttachmentId());
        entity.setLogoAttachmentId(inputDto.getLogoAttachmentId());
        return merchantDao.update(entity);
    }

    @Override
    public Map<String, DataMerchantListOutputDto> mapByIdSet(IdSetRequest request) {
        if (null == request || CollectionUtil.isEmpty(request.getIdSet())) {
            return Map.of();
        }
        List<DataMerchantEntity> entityList = merchantDao.listByIdSet(request.getIdSet());
        if (CollectionUtil.isEmpty(entityList)) {
            return Map.of();
        }
        List<DataMerchantListOutputDto> list =
                JSONUtil.toList(JSONUtil.toJsonStr(entityList), DataMerchantListOutputDto.class);
        return list.stream().collect(Collectors.toMap(DataMerchantListOutputDto::getId, item -> item, (a, b) -> a));
    }

    private void validatePolicy(BigDecimal registeredCapital,
                                BigDecimal depositAmount,
                                BigDecimal commissionRate,
                                Long licenseValidFrom,
                                Long licenseValidTo,
                                Long contractStartTime,
                                Long contractEndTime) {
        if (null != registeredCapital && registeredCapital.compareTo(BigDecimal.ZERO) < 0) {
            throw new DataBusinessException("data.merchant.service.validate.registeredCapital", "注册资本不能小于0");
        }
        if (null != depositAmount && depositAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new DataBusinessException("data.merchant.service.validate.depositAmount", "保证金金额不能小于0");
        }
        if (null != commissionRate
                && (commissionRate.compareTo(BigDecimal.ZERO) < 0 || commissionRate.compareTo(BigDecimal.ONE) > 0)) {
            throw new DataBusinessException("data.merchant.service.validate.commissionRate", "佣金比例必须在0~1之间");
        }
        if (null != licenseValidFrom && null != licenseValidTo && licenseValidFrom > licenseValidTo) {
            throw new DataBusinessException("data.merchant.service.validate.licenseValid", "营业执照有效期开始时间不能晚于结束时间");
        }
        if (null != contractStartTime && null != contractEndTime && contractStartTime > contractEndTime) {
            throw new DataBusinessException("data.merchant.service.validate.contract", "合同有效期开始时间不能晚于结束时间");
        }
    }
}
