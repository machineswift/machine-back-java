package com.machine.client.scm.product.validation;

import com.machine.client.scm.product.dto.ScmMediaFileItemDto;
import com.machine.client.scm.product.dto.ScmMediaItemDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 校验同一个媒体列表内 attachmentGroup 不重复。
 *
 * <p>同时支持读模型 {@link ScmMediaItemDto} 与写模型 {@link ScmMediaFileItemDto}；
 * 直接标注在 mediaList 字段上，Web 层（管理端 VO）与 Feign 调用（Client InputDto）
 * 两侧都会在写库前拦截，避免落到数据库唯一键报错。
 */
public class UniqueAttachmentGroupValidator
        implements ConstraintValidator<UniqueAttachmentGroup, List<?>> {

    @Override
    public boolean isValid(List<?> mediaList, ConstraintValidatorContext context) {
        if (mediaList == null || mediaList.isEmpty()) {
            return true;
        }
        Set<String> groups = new HashSet<>();
        for (Object media : mediaList) {
            String attachmentGroup = getAttachmentGroup(media);
            if (attachmentGroup == null || attachmentGroup.isBlank()) {
                // 空分组由 @NotBlank 负责，这里不重复报错
                continue;
            }
            if (!groups.add(attachmentGroup)) {
                return false;
            }
        }
        return true;
    }

    private String getAttachmentGroup(Object media) {
        if (media instanceof ScmMediaItemDto item) {
            return item.getAttachmentGroup();
        }
        if (media instanceof ScmMediaFileItemDto item) {
            return item.getAttachmentGroup();
        }
        return null;
    }
}
