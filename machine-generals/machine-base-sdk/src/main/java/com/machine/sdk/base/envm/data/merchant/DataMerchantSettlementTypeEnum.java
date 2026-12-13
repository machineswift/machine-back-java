package com.machine.sdk.base.envm.data.merchant;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 商家结算方式
 */
@Getter
@AllArgsConstructor
public enum DataMerchantSettlementTypeEnum implements BaseEnum<DataMerchantSettlementTypeEnum, String> {
    /** 平台代收 */
    PLATFORM("PLATFORM", "平台代收"),
    /** 自主结算 */
    SELF("SELF", "自主结算");
    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }

}
