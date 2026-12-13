package com.machine.client.scm.product.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 校验媒体列表中的 attachmentGroup 不重复。
 *
 * <p>对应唯一约束：
 * {@code uk_t_scm_spu_media_01 (spu_id, attachment_group)}、
 * {@code uk_t_scm_product_media_01 (product_id, attachment_group)}、
 * {@code uk_t_scm_sku_media_01 (sku_id, attachment_group)}。
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueAttachmentGroupValidator.class)
@Documented
public @interface UniqueAttachmentGroup {

    String message() default "媒体分组不能重复，同一 SPU/商品/SKU 下 attachmentGroup 必须唯一";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
