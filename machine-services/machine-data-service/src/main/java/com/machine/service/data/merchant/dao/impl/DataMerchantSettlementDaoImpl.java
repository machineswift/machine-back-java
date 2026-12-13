package com.machine.service.data.merchant.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.machine.service.data.merchant.dao.IDataMerchantSettlementDao;
import com.machine.service.data.merchant.dao.mapper.DataMerchantSettlementMapper;
import com.machine.service.data.merchant.dao.mapper.entity.DataMerchantSettlementEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DataMerchantSettlementDaoImpl implements IDataMerchantSettlementDao {

    @Autowired
    private DataMerchantSettlementMapper dataMerchantSettlementMapper;

    @Override
    public String insert(DataMerchantSettlementEntity entity) {
        dataMerchantSettlementMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int update(DataMerchantSettlementEntity entity) {
        return dataMerchantSettlementMapper.updateById(entity);
    }

    @Override
    public int deleteById(String id) {
        if (StrUtil.isBlank(id)) {
            return 0;
        }
        return dataMerchantSettlementMapper.deleteById(id);
    }

    @Override
    public DataMerchantSettlementEntity getById(String id) {
        if (StrUtil.isBlank(id)) {
            return null;
        }
        return dataMerchantSettlementMapper.selectById(id);
    }

    @Override
    public List<DataMerchantSettlementEntity> listByMerchantId(String merchantId) {
        if (StrUtil.isBlank(merchantId)) {
            return List.of();
        }
        Wrapper<DataMerchantSettlementEntity> wrapper = new LambdaQueryWrapper<DataMerchantSettlementEntity>()
                .eq(DataMerchantSettlementEntity::getMerchantId, merchantId)
                .orderByDesc(DataMerchantSettlementEntity::getSort)
                .orderByDesc(DataMerchantSettlementEntity::getCreateTime);
        return dataMerchantSettlementMapper.selectList(wrapper);
    }

    @Override
    public DataMerchantSettlementEntity getDefaultByMerchantId(String merchantId) {
        if (StrUtil.isBlank(merchantId)) {
            return null;
        }
        Wrapper<DataMerchantSettlementEntity> wrapper = new LambdaQueryWrapper<DataMerchantSettlementEntity>()
                .eq(DataMerchantSettlementEntity::getMerchantId, merchantId)
                .eq(DataMerchantSettlementEntity::getDefaultFlag, Boolean.TRUE);
        return dataMerchantSettlementMapper.selectOne(wrapper);
    }

    @Override
    public DataMerchantSettlementEntity getByMerchantIdAndAccountNo(String merchantId,
                                                                    String accountNo) {
        if (StrUtil.isBlank(merchantId) || StrUtil.isBlank(accountNo)) {
            return null;
        }
        Wrapper<DataMerchantSettlementEntity> wrapper = new LambdaQueryWrapper<DataMerchantSettlementEntity>()
                .eq(DataMerchantSettlementEntity::getMerchantId, merchantId)
                .eq(DataMerchantSettlementEntity::getAccountNo, accountNo);
        return dataMerchantSettlementMapper.selectOne(wrapper);
    }

    @Override
    public int clearDefaultFlag(String merchantId) {
        if (StrUtil.isBlank(merchantId)) {
            return 0;
        }
        return dataMerchantSettlementMapper.update(null, new LambdaUpdateWrapper<DataMerchantSettlementEntity>()
                .set(DataMerchantSettlementEntity::getDefaultFlag, false)
                .eq(DataMerchantSettlementEntity::getMerchantId, merchantId)
                .eq(DataMerchantSettlementEntity::getDefaultFlag, true));
    }
}
