package com.machine.sdk.base.envm.data.merchant;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 商家类型
 */
@Getter
@AllArgsConstructor
public enum DataMerchantTypeEnum implements BaseEnum<DataMerchantTypeEnum, String> {
    /** 自营 */
    SELF("SELF", "自营"),
    /** 入驻 */
    POP("POP", "入驻"),
    /** 供货 */
    SUPPLIER("SUPPLIER", "供货");
    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }

}
