package com.machine.starter.obs.validate.impl;

import com.machine.client.scm.product.IScmProductClient;
import com.machine.client.scm.product.dto.output.ScmProductDetailOutputDto;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductAttachmentGroupEnum;
import com.machine.sdk.base.exception.data.DataObsBusinessException;
import com.machine.sdk.base.model.dto.IdNameDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.starter.obs.validate.IModuleEntityValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
public class ScmProductValidatorImpl implements IModuleEntityValidator {

    private final static Set<String> ATTACHMENT_GROUP_SET = Arrays
            .stream(ScmProductAttachmentGroupEnum.values())
            .map(Enum::name)
            .collect(Collectors.toSet());

    // 延迟解析，避免附件校验注册表与 SCM 商品服务（依赖附件服务）形成启动期循环依赖
    @Autowired
    private ObjectProvider<IScmProductClient> scmProductClientProvider;

    @Override
    public ModuleEntityEnum getSupportedEnum() {
        return ModuleEntityEnum.SCM_PRODUCT;
    }

    @Override
    public void validateAttachmentGroup(String attachmentGroup) {
        if (ATTACHMENT_GROUP_SET.contains(attachmentGroup)) {
            return;
        }

        log.error("商品附件分组不支持,attachmentGroup:{}", attachmentGroup);
        throw new DataObsBusinessException("data.obs.validate.SCM_PRODUCT.attachmentGroupNotSupported",
                "商品附件分组不支持");
    }

    @Override
    public void validateEntityId(String entityId) {
        // 商品附件由 SCM 服务在创建商品的同一事务内写入，
        // 数据服务回调查询时商品尚未提交，因此此处不做存在性校验，由调用方保证。
    }

    @Override
    public IdNameDto getNameInfo(String entityId) {
        IScmProductClient scmProductClient = scmProductClientProvider.getIfAvailable();
        if (null == scmProductClient) {
            return null;
        }
        ScmProductDetailOutputDto outputDto = scmProductClient.getById(new IdRequest(entityId));
        if (null == outputDto) {
            return null;
        }
        return new IdNameDto(entityId, outputDto.getName());
    }
}
