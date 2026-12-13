package com.machine.sdk.base.envm.data.merchant;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 商家入驻渠道
 */
@Getter
@AllArgsConstructor
public enum DataMerchantEntryChannelEnum implements BaseEnum<DataMerchantEntryChannelEnum, String> {
    /** 自主入驻 */
    SELF("SELF", "自主入驻"),
    /** 平台邀约 */
    INVITE("INVITE", "平台邀约"),
    /** 批量导入 */
    IMPORT("IMPORT", "批量导入");
    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }

}
