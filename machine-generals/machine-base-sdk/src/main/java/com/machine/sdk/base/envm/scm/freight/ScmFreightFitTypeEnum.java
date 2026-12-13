package com.machine.sdk.base.envm.scm.freight;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 运费模板适用范围
 */
@Getter
@AllArgsConstructor
public enum ScmFreightFitTypeEnum implements BaseEnum<ScmFreightFitTypeEnum, String> {
    /** 单品运费 */
    SINGLE("SINGLE", "单品运费"),
    /** 店铺运费 */
    SHOP("SHOP", "店铺运费"),
    /** 单品 + 店铺混合 */
    MIX("MIX", "单品+店铺混合");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
