package com.machine.service.data.merchant.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.machine.sdk.base.envm.data.merchant.DataMerchantQualificationTypeEnum;
import com.machine.service.data.merchant.dao.IDataMerchantQualificationDao;
import com.machine.service.data.merchant.dao.mapper.DataMerchantQualificationMapper;
import com.machine.service.data.merchant.dao.mapper.entity.DataMerchantQualificationEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DataMerchantQualificationDaoImpl implements IDataMerchantQualificationDao {

    @Autowired
    private DataMerchantQualificationMapper dataMerchantQualificationMapper;

    @Override
    public String insert(DataMerchantQualificationEntity entity) {
        dataMerchantQualificationMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int update(DataMerchantQualificationEntity entity) {
        return dataMerchantQualificationMapper.updateById(entity);
    }

    @Override
    public int deleteById(String id) {
        if (StrUtil.isBlank(id)) {
            return 0;
        }
        return dataMerchantQualificationMapper.deleteById(id);
    }

    @Override
    public DataMerchantQualificationEntity getById(String id) {
        if (StrUtil.isBlank(id)) {
            return null;
        }
        return dataMerchantQualificationMapper.selectById(id);
    }

    @Override
    public List<DataMerchantQualificationEntity> listByMerchantId(String merchantId) {
        if (StrUtil.isBlank(merchantId)) {
            return List.of();
        }
        Wrapper<DataMerchantQualificationEntity> wrapper = new LambdaQueryWrapper<DataMerchantQualificationEntity>()
                .eq(DataMerchantQualificationEntity::getMerchantId, merchantId)
                .orderByDesc(DataMerchantQualificationEntity::getSort)
                .orderByDesc(DataMerchantQualificationEntity::getCreateTime);
        return dataMerchantQualificationMapper.selectList(wrapper);
    }

    @Override
    public DataMerchantQualificationEntity getByMerchantIdAndTypeAndCertificateNo(String merchantId,
                                                                                  DataMerchantQualificationTypeEnum type,
                                                                                  String certificateNo) {
        if (StrUtil.isBlank(merchantId) || null == type || StrUtil.isBlank(certificateNo)) {
            return null;
        }
        Wrapper<DataMerchantQualificationEntity> wrapper = new LambdaQueryWrapper<DataMerchantQualificationEntity>()
                .eq(DataMerchantQualificationEntity::getMerchantId, merchantId)
                .eq(DataMerchantQualificationEntity::getType, type)
                .eq(DataMerchantQualificationEntity::getCertificateNo, certificateNo);
        return dataMerchantQualificationMapper.selectOne(wrapper);
    }

    @Override
    public List<DataMerchantQualificationEntity> listByMerchantIdAndType(String merchantId,
                                                                         DataMerchantQualificationTypeEnum type) {
        if (StrUtil.isBlank(merchantId) || type == null) {
            return List.of();
        }
        Wrapper<DataMerchantQualificationEntity> wrapper = new LambdaQueryWrapper<DataMerchantQualificationEntity>()
                .eq(DataMerchantQualificationEntity::getMerchantId, merchantId)
                .eq(DataMerchantQualificationEntity::getType, type)
                .orderByDesc(DataMerchantQualificationEntity::getSort)
                .orderByDesc(DataMerchantQualificationEntity::getCreateTime);
        return dataMerchantQualificationMapper.selectList(wrapper);
    }
}
