package com.machine.service.data.merchant.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementCreateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementSetDefaultInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementUpdateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantSettlementUpdateStatusInputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantSettlementDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantSettlementListOutputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.exception.data.DataBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.service.data.merchant.dao.IDataMerchantDao;
import com.machine.service.data.merchant.dao.IDataMerchantSettlementDao;
import com.machine.service.data.merchant.dao.mapper.entity.DataMerchantSettlementEntity;
import com.machine.service.data.merchant.service.IDataMerchantSettlementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class DataMerchantSettlementServiceImpl implements IDataMerchantSettlementService {

    @Autowired
    private IDataMerchantDao merchantDao;

    @Autowired
    private IDataMerchantSettlementDao settlementDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(DataMerchantSettlementCreateInputDto inputDto) {
        if (null == merchantDao.getById(inputDto.getMerchantId())) {
            throw new DataBusinessException("data.merchant.settlement.create.merchantNotExists", "商家不存在");
        }
        if (StrUtil.isBlank(inputDto.getAccountNo())) {
            throw new DataBusinessException("data.merchant.settlement.create.accountNoRequired", "银行账号不能为空");
        }
        if (null != settlementDao.getByMerchantIdAndAccountNo(inputDto.getMerchantId(), inputDto.getAccountNo())) {
            throw new DataBusinessException("data.merchant.settlement.create.accountNoExists", "该商家下银行账号已存在");
        }

        DataMerchantSettlementEntity insertEntity =
                JSONUtil.toBean(JSONUtil.toJsonStr(inputDto), DataMerchantSettlementEntity.class);
        insertEntity.setId(null);
        //设置默认账户时，先清空该商家的其它默认账户
        boolean defaultFlag = Boolean.TRUE.equals(inputDto.getDefaultFlag());
        if (defaultFlag) {
            settlementDao.clearDefaultFlag(inputDto.getMerchantId());
        } else if (null == settlementDao.getDefaultByMerchantId(inputDto.getMerchantId())) {
            //商家还没有默认账户时，首个账户自动设为默认
            defaultFlag = true;
        }
        insertEntity.setDefaultFlag(defaultFlag);
        if (StrUtil.isBlank(insertEntity.getCurrency())) {
            insertEntity.setCurrency("CNY");
        }
        // 新增结算账户默认禁用，由列表中的状态开关手动启用
        insertEntity.setStatus(StatusEnum.DISABLE);
        if (null == insertEntity.getSort()) {
            insertEntity.setSort(0L);
        }
        return settlementDao.insert(insertEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(IdRequest request) {
        DataMerchantSettlementEntity entity = settlementDao.getById(request.getId());
        if (null == entity) {
            return 0;
        }
        if (Boolean.TRUE.equals(entity.getDefaultFlag())) {
            throw new DataBusinessException("data.merchant.settlement.delete.defaultAccount", "默认结算账户不能删除，请先设置其它默认账户");
        }
        return settlementDao.deleteById(request.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(DataMerchantSettlementUpdateInputDto inputDto) {
        DataMerchantSettlementEntity entity = settlementDao.getById(inputDto.getId());
        if (null == entity) {
            return 0;
        }
        if (StrUtil.isNotBlank(inputDto.getAccountNo())) {
            DataMerchantSettlementEntity entityByAccountNo =
                    settlementDao.getByMerchantIdAndAccountNo(entity.getMerchantId(), inputDto.getAccountNo());
            if (null != entityByAccountNo && !entityByAccountNo.getId().equals(entity.getId())) {
                throw new DataBusinessException("data.merchant.settlement.update.accountNoExists", "该商家下银行账号已存在");
            }
        }
        //默认账户不允许直接取消，只能通过 set_default 切换
        if (Boolean.TRUE.equals(entity.getDefaultFlag()) && Boolean.FALSE.equals(inputDto.getDefaultFlag())) {
            throw new DataBusinessException("data.merchant.settlement.update.defaultAccount", "默认结算账户不能取消，请直接设置其它默认账户");
        }
        if (Boolean.TRUE.equals(inputDto.getDefaultFlag())) {
            settlementDao.clearDefaultFlag(entity.getMerchantId());
        }

        DataMerchantSettlementEntity updateEntity =
                JSONUtil.toBean(JSONUtil.toJsonStr(inputDto), DataMerchantSettlementEntity.class);
        updateEntity.setId(entity.getId());
        return settlementDao.update(updateEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int setDefault(DataMerchantSettlementSetDefaultInputDto inputDto) {
        DataMerchantSettlementEntity entity = settlementDao.getById(inputDto.getId());
        if (null == entity) {
            return 0;
        }
        if (Boolean.TRUE.equals(entity.getDefaultFlag())) {
            return 0;
        }
        settlementDao.clearDefaultFlag(entity.getMerchantId());
        DataMerchantSettlementEntity updateEntity = new DataMerchantSettlementEntity();
        updateEntity.setId(entity.getId());
        updateEntity.setDefaultFlag(true);
        return settlementDao.update(updateEntity);
    }

    @Override
    public DataMerchantSettlementDetailOutputDto detail(IdRequest request) {
        DataMerchantSettlementEntity entity = settlementDao.getById(request.getId());
        if (null == entity) {
            return null;
        }
        return JSONUtil.toBean(JSONUtil.toJsonStr(entity), DataMerchantSettlementDetailOutputDto.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateStatus(DataMerchantSettlementUpdateStatusInputDto inputDto) {
        DataMerchantSettlementEntity entity = settlementDao.getById(inputDto.getId());
        if (null == entity) {
            return 0;
        }
        DataMerchantSettlementEntity updateEntity = new DataMerchantSettlementEntity();
        updateEntity.setId(entity.getId());
        updateEntity.setStatus(inputDto.getStatus());
        return settlementDao.update(updateEntity);
    }

    @Override
    public List<DataMerchantSettlementListOutputDto> listByMerchantId(IdRequest request) {
        List<DataMerchantSettlementEntity> entityList = settlementDao.listByMerchantId(request.getId());
        return JSONUtil.toList(JSONUtil.toJsonStr(entityList), DataMerchantSettlementListOutputDto.class);
    }
}
