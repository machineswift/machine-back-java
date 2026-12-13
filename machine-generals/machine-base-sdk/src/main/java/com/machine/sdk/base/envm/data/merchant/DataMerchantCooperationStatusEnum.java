package com.machine.sdk.base.envm.data.merchant;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 商家合作状态
 */
@Getter
@AllArgsConstructor
public enum DataMerchantCooperationStatusEnum implements BaseEnum<DataMerchantCooperationStatusEnum, String> {
    /** 待入驻 */
    PENDING("PENDING", "待入驻"),
    /** 合作中 */
    ACTIVE("ACTIVE", "合作中"),
    /** 冻结 */
    FROZEN("FROZEN", "冻结"),
    /** 已退出 */
    EXITED("EXITED", "已退出");
    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }

}
