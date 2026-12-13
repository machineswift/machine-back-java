package com.machine.starter.obs.validate.impl;

import com.machine.client.scm.product.IScmSpuClient;
import com.machine.client.scm.product.dto.output.ScmSpuDetailOutputDto;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.scm.product.ScmSpuAttachmentGroupEnum;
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
public class ScmSpuValidatorImpl implements IModuleEntityValidator {

    private final static Set<String> ATTACHMENT_GROUP_SET = Arrays
            .stream(ScmSpuAttachmentGroupEnum.values())
            .map(Enum::name)
            .collect(Collectors.toSet());

    // 延迟解析，避免附件校验注册表与 SCM SPU 服务（依赖附件服务）形成启动期循环依赖
    @Autowired
    private ObjectProvider<IScmSpuClient> scmSpuClientProvider;

    @Override
    public ModuleEntityEnum getSupportedEnum() {
        return ModuleEntityEnum.SCM_SPU;
    }

    @Override
    public void validateAttachmentGroup(String attachmentGroup) {
        if (ATTACHMENT_GROUP_SET.contains(attachmentGroup)) {
            return;
        }

        log.error("SPU附件分组不支持,attachmentGroup:{}", attachmentGroup);
        throw new DataObsBusinessException("data.obs.validate.SCM_SPU.attachmentGroupNotSupported",
                "SPU附件分组不支持");
    }

    @Override
    public void validateEntityId(String entityId) {
        // SPU 媒体附件由 SCM 服务在创建 SPU 的同一事务内写入，
        // 数据服务回调查询时 SPU 尚未提交，因此此处不做存在性校验，由调用方保证。
    }

    @Override
    public IdNameDto getNameInfo(String entityId) {
        IScmSpuClient scmSpuClient = scmSpuClientProvider.getIfAvailable();
        if (null == scmSpuClient) {
            return null;
        }
        ScmSpuDetailOutputDto outputDto = scmSpuClient.getById(new IdRequest(entityId));
        if (null == outputDto) {
            return null;
        }
        return new IdNameDto(entityId, outputDto.getName());
    }
}
