package com.machine.service.data.merchant.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.client.data.merchant.dto.input.DataMerchantQualificationCreateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantQualificationUpdateInputDto;
import com.machine.client.data.merchant.dto.input.DataMerchantQualificationUpdateStatusInputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantQualificationDetailOutputDto;
import com.machine.client.data.merchant.dto.output.DataMerchantQualificationListOutputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.exception.data.DataBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.service.data.merchant.dao.IDataMerchantDao;
import com.machine.service.data.merchant.dao.IDataMerchantQualificationDao;
import com.machine.service.data.merchant.dao.mapper.entity.DataMerchantQualificationEntity;
import com.machine.service.data.merchant.service.IDataMerchantQualificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class DataMerchantQualificationServiceImpl implements IDataMerchantQualificationService {

    @Autowired
    private IDataMerchantDao merchantDao;

    @Autowired
    private IDataMerchantQualificationDao qualificationDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(DataMerchantQualificationCreateInputDto inputDto) {
        if (null == merchantDao.getById(inputDto.getMerchantId())) {
            throw new DataBusinessException("data.merchant.qualification.create.merchantNotExists", "商家不存在");
        }
        validateValidRange(inputDto.getValidFrom(), inputDto.getValidTo());
        if (StrUtil.isNotBlank(inputDto.getCertificateNo())) {
            DataMerchantQualificationEntity entity = qualificationDao.getByMerchantIdAndTypeAndCertificateNo(
                    inputDto.getMerchantId(), inputDto.getType(), inputDto.getCertificateNo());
            if (null != entity) {
                throw new DataBusinessException("data.merchant.qualification.create.certificateNoExists", "该类型下的证件编号已存在");
            }
        }

        DataMerchantQualificationEntity insertEntity =
                JSONUtil.toBean(JSONUtil.toJsonStr(inputDto), DataMerchantQualificationEntity.class);
        insertEntity.setId(null);
        // 新增资质默认禁用，由列表中的状态开关手动启用
        insertEntity.setStatus(StatusEnum.DISABLE);
        if (null == insertEntity.getSort()) {
            insertEntity.setSort(0L);
        }
        return qualificationDao.insert(insertEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(IdRequest request) {
        return qualificationDao.deleteById(request.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(DataMerchantQualificationUpdateInputDto inputDto) {
        DataMerchantQualificationEntity entity = qualificationDao.getById(inputDto.getId());
        if (null == entity) {
            return 0;
        }
        validateValidRange(inputDto.getValidFrom(), inputDto.getValidTo());
        if (StrUtil.isNotBlank(inputDto.getCertificateNo())) {
            DataMerchantQualificationEntity entityByCertificateNo =
                    qualificationDao.getByMerchantIdAndTypeAndCertificateNo(
                            entity.getMerchantId(), inputDto.getType(), inputDto.getCertificateNo());
            if (null != entityByCertificateNo && !entityByCertificateNo.getId().equals(entity.getId())) {
                throw new DataBusinessException("data.merchant.qualification.update.certificateNoExists", "该类型下的证件编号已存在");
            }
        }

        DataMerchantQualificationEntity updateEntity =
                JSONUtil.toBean(JSONUtil.toJsonStr(inputDto), DataMerchantQualificationEntity.class);
        updateEntity.setId(entity.getId());
        return qualificationDao.update(updateEntity);
    }

    @Override
    public DataMerchantQualificationDetailOutputDto detail(IdRequest request) {
        DataMerchantQualificationEntity entity = qualificationDao.getById(request.getId());
        if (null == entity) {
            return null;
        }
        return JSONUtil.toBean(JSONUtil.toJsonStr(entity), DataMerchantQualificationDetailOutputDto.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateStatus(DataMerchantQualificationUpdateStatusInputDto inputDto) {
        DataMerchantQualificationEntity entity = qualificationDao.getById(inputDto.getId());
        if (null == entity) {
            return 0;
        }
        DataMerchantQualificationEntity updateEntity = new DataMerchantQualificationEntity();
        updateEntity.setId(entity.getId());
        updateEntity.setStatus(inputDto.getStatus());
        return qualificationDao.update(updateEntity);
    }

    @Override
    public List<DataMerchantQualificationListOutputDto> listByMerchantId(IdRequest request) {
        List<DataMerchantQualificationEntity> entityList = qualificationDao.listByMerchantId(request.getId());
        return JSONUtil.toList(JSONUtil.toJsonStr(entityList), DataMerchantQualificationListOutputDto.class);
    }

    private void validateValidRange(Long validFrom, Long validTo) {
        if (null != validFrom && null != validTo && validFrom > validTo) {
            throw new DataBusinessException("data.merchant.qualification.validate.validRange", "证件有效期开始时间不能晚于结束时间");
        }
    }
}
