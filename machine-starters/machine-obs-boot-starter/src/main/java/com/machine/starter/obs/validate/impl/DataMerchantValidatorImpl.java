package com.machine.starter.obs.validate.impl;

import com.machine.client.data.merchant.IDataMerchantClient;
import com.machine.client.data.merchant.dto.output.DataMerchantDetailOutputDto;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantAttachmentGroupEnum;
import com.machine.sdk.base.exception.data.DataObsBusinessException;
import com.machine.sdk.base.model.dto.IdNameDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.starter.obs.validate.IModuleEntityValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
public class DataMerchantValidatorImpl implements IModuleEntityValidator {

    private final static Set<String> ATTACHMENT_GROUP_SET = Arrays.stream(
                    DataMerchantAttachmentGroupEnum.values())
            .map(Enum::name)
            .collect(Collectors.toSet());

    @Autowired
    private IDataMerchantClient dataMerchantClient;

    @Override
    public ModuleEntityEnum getSupportedEnum() {
        return ModuleEntityEnum.DATA_MERCHANT;
    }

    @Override
    public void validateAttachmentGroup(String attachmentGroup) {
        if (ATTACHMENT_GROUP_SET.contains(attachmentGroup)) {
            return;
        }

        log.error("商家附件分组不支持,attachmentGroup:{}", attachmentGroup);
        throw new DataObsBusinessException("data.obs.validate.DATA_MERCHANT.attachmentGroupNotSupported", "商家附件分组不支持");
    }

    @Override
    public void validateEntityId(String entityId) {
        DataMerchantDetailOutputDto outputDto = dataMerchantClient.detail(new IdRequest(entityId));
        if (null == outputDto) {
            throw new DataObsBusinessException("data.obs.validate.DATA_MERCHANT.entityNotExists", "商家不存在");
        }
    }

    @Override
    public IdNameDto getNameInfo(String entityId) {
        DataMerchantDetailOutputDto outputDto = dataMerchantClient.detail(new IdRequest(entityId));
        if (null == outputDto) {
            return null;
        }
        return new IdNameDto(entityId, outputDto.getName());
    }

}
