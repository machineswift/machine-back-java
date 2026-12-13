package com.machine.sdk.base.envm.data.merchant;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 商家结算账户类型
 */
@Getter
@AllArgsConstructor
public enum DataMerchantAccountTypeEnum implements BaseEnum<DataMerchantAccountTypeEnum, String> {
    /** 对公 */
    PUBLIC("PUBLIC", "对公"),
    /** 对私 */
    PRIVATE("PRIVATE", "对私");
    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }

}
