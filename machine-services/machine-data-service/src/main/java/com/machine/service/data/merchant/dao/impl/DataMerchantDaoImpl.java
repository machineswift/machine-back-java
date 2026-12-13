package com.machine.service.data.merchant.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.data.merchant.dto.input.DataMerchantPageInputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.service.data.merchant.dao.IDataMerchantDao;
import com.machine.service.data.merchant.dao.mapper.DataMerchantMapper;
import com.machine.service.data.merchant.dao.mapper.entity.DataMerchantEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public class DataMerchantDaoImpl implements IDataMerchantDao {

    @Autowired
    private DataMerchantMapper dataMerchantMapper;

    @Override
    public String insert(DataMerchantEntity entity) {
        dataMerchantMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int update(DataMerchantEntity entity) {
        return dataMerchantMapper.updateById(entity);
    }

    @Override
    public int updateStatus(String id,
                            StatusEnum status) {
        DataMerchantEntity entity = new DataMerchantEntity();
        entity.setId(id);
        entity.setStatus(status);
        return dataMerchantMapper.updateById(entity);
    }

    @Override
    public int updateAuditStatus(String id,
                                 PceAuditStatusEnum auditStatus) {
        DataMerchantEntity entity = new DataMerchantEntity();
        entity.setId(id);
        entity.setAuditStatus(auditStatus);
        return dataMerchantMapper.updateById(entity);
    }

    @Override
    public DataMerchantEntity getById(String id) {
        if (StrUtil.isBlank(id)) {
            return null;
        }
        return dataMerchantMapper.selectById(id);
    }

    @Override
    public DataMerchantEntity getByCode(String code) {
        if (StrUtil.isBlank(code)) {
            return null;
        }
        Wrapper<DataMerchantEntity> wrapper = new LambdaQueryWrapper<DataMerchantEntity>()
                .eq(DataMerchantEntity::getCode, code);
        return dataMerchantMapper.selectOne(wrapper);
    }

    @Override
    public DataMerchantEntity getByLicenseNo(String licenseNo) {
        if (StrUtil.isBlank(licenseNo)) {
            return null;
        }
        Wrapper<DataMerchantEntity> wrapper = new LambdaQueryWrapper<DataMerchantEntity>()
                .eq(DataMerchantEntity::getLicenseNo, licenseNo);
        return dataMerchantMapper.selectOne(wrapper);
    }

    @Override
    public List<DataMerchantEntity> selectByIds(Collection<String> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return List.of();
        }
        return dataMerchantMapper.selectByIds(ids);
    }

    @Override
    public List<DataMerchantEntity> listByStatus(StatusEnum status) {
        if (status == null) {
            return List.of();
        }
        Wrapper<DataMerchantEntity> wrapper = new LambdaQueryWrapper<DataMerchantEntity>()
                .eq(DataMerchantEntity::getStatus, status)
                .orderByDesc(DataMerchantEntity::getCreateTime);
        return dataMerchantMapper.selectList(wrapper);
    }

    @Override
    public Page<DataMerchantEntity> selectPage(DataMerchantPageInputDto inputDto) {
        Page<DataMerchantEntity> page = new Page<>(inputDto.getCurrent(), inputDto.getSize());
        Wrapper<DataMerchantEntity> wrapper = new LambdaQueryWrapper<DataMerchantEntity>()
                .like(StrUtil.isNotBlank(inputDto.getCode()), DataMerchantEntity::getCode, inputDto.getCode())
                .like(StrUtil.isNotBlank(inputDto.getName()), DataMerchantEntity::getName, inputDto.getName())
                .eq(null != inputDto.getType(), DataMerchantEntity::getType, inputDto.getType())
                .eq(null != inputDto.getStatus(), DataMerchantEntity::getStatus, inputDto.getStatus())
                .eq(null != inputDto.getAuditStatus(), DataMerchantEntity::getAuditStatus, inputDto.getAuditStatus())
                .eq(null != inputDto.getCooperationStatus(), DataMerchantEntity::getCooperationStatus, inputDto.getCooperationStatus())
                .like(StrUtil.isNotBlank(inputDto.getContactPhone()), DataMerchantEntity::getContactPhone, inputDto.getContactPhone())
                .ge(null != inputDto.getCreateStartTime(), DataMerchantEntity::getCreateTime, inputDto.getCreateStartTime())
                .le(null != inputDto.getCreateEndTime(), DataMerchantEntity::getCreateTime, inputDto.getCreateEndTime())
                .ge(null != inputDto.getUpdateStartTime(), DataMerchantEntity::getUpdateTime, inputDto.getUpdateStartTime())
                .le(null != inputDto.getUpdateEndTime(), DataMerchantEntity::getUpdateTime, inputDto.getUpdateEndTime())
                .in(CollectionUtil.isNotEmpty(inputDto.getCreateBySet()), DataMerchantEntity::getCreateBy, inputDto.getCreateBySet())
                .in(CollectionUtil.isNotEmpty(inputDto.getUpdateBySet()), DataMerchantEntity::getUpdateBy, inputDto.getUpdateBySet())
                .orderByDesc(DataMerchantEntity::getCreateTime);
        return dataMerchantMapper.selectPage(page, wrapper);
    }


    @Override
    public List<DataMerchantEntity> listByIdSet(Collection<String> idSet) {
        if (CollectionUtil.isEmpty(idSet)) {
            return List.of();
        }
        return dataMerchantMapper.selectByIds(idSet);
    }
}
