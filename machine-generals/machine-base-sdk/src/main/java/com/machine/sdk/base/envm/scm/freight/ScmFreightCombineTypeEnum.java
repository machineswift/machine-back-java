package com.machine.sdk.base.envm.scm.freight;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 一单多品运费计算方式
 */
@Getter
@AllArgsConstructor
public enum ScmFreightCombineTypeEnum implements BaseEnum<ScmFreightCombineTypeEnum, String> {
    /** 叠加计算 */
    SUM("SUM", "叠加计算"),
    /** 按最高值计算 */
    MAX("MAX", "按最高值计算");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
