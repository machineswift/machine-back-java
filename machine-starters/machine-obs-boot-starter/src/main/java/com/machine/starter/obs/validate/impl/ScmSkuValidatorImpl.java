package com.machine.starter.obs.validate.impl;

import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.scm.product.ScmSkuAttachmentGroupEnum;
import com.machine.sdk.base.exception.data.DataObsBusinessException;
import com.machine.sdk.base.model.dto.IdNameDto;
import com.machine.starter.obs.validate.IModuleEntityValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
public class ScmSkuValidatorImpl implements IModuleEntityValidator {

    private final static Set<String> ATTACHMENT_GROUP_SET = Arrays
            .stream(ScmSkuAttachmentGroupEnum.values())
            .map(Enum::name)
            .collect(Collectors.toSet());

    @Override
    public ModuleEntityEnum getSupportedEnum() {
        return ModuleEntityEnum.SCM_SKU;
    }

    @Override
    public void validateAttachmentGroup(String attachmentGroup) {
        if (ATTACHMENT_GROUP_SET.contains(attachmentGroup)) {
            return;
        }

        log.error("SKU附件分组不支持,attachmentGroup:{}", attachmentGroup);
        throw new DataObsBusinessException("data.obs.validate.SCM_SKU.attachmentGroupNotSupported",
                "SKU附件分组不支持");
    }

    @Override
    public void validateEntityId(String entityId) {
        // SKU 附件由 SCM 服务在保存 SKU 的同一事务内写入，
        // 数据服务回调查询时 SKU 尚未提交，因此此处不做存在性校验，由调用方保证。
    }

    @Override
    public IdNameDto getNameInfo(String entityId) {
        // SKU 暂无对外详情接口，附件日志中的实体名称留空，由调用方按需补充。
        return null;
    }
}
