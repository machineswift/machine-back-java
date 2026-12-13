package com.machine.sdk.base.envm.scm.freight;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 运费模板计费方式
 */
@Getter
@AllArgsConstructor
public enum ScmFreightChargeTypeEnum implements BaseEnum<ScmFreightChargeTypeEnum, String> {
    /** 按件数 */
    QUANTITY("QUANTITY", "按件数"),
    /** 按重量（kg） */
    WEIGHT("WEIGHT", "按重量(kg)"),
    /** 按体积（m³） */
    VOLUME("VOLUME", "按体积(m³)");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
