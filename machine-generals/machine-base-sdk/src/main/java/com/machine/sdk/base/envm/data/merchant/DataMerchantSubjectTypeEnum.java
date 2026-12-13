package com.machine.sdk.base.envm.data.merchant;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 商家主体类型
 */
@Getter
@AllArgsConstructor
public enum DataMerchantSubjectTypeEnum implements BaseEnum<DataMerchantSubjectTypeEnum, String> {
    /** 企业 */
    COMPANY("COMPANY", "企业"),
    /** 个体工商户 */
    INDIVIDUAL("INDIVIDUAL", "个体工商户"),
    /** 个人 */
    PERSONAL("PERSONAL", "个人");
    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }

}
