package com.machine.sdk.base.envm.data.merchant;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 商家结算周期
 */
@Getter
@AllArgsConstructor
public enum DataMerchantSettlementCycleEnum implements BaseEnum<DataMerchantSettlementCycleEnum, String> {
    /** 次日结 */
    T1("T1", "次日结"),
    /** 周结 */
    T7("T7", "周结"),
    /** 月结 */
    M1("M1", "月结");
    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }

}
