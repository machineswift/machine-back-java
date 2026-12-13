package com.machine.sdk.base.envm.data.merchant;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 商家附件分组
 */
@Getter
@AllArgsConstructor
public enum DataMerchantAttachmentGroupEnum implements BaseEnum<DataMerchantAttachmentGroupEnum, String> {
    /** 营业执照 */
    LICENSE("LICENSE", "营业执照"),
    /** 商家LOGO */
    LOGO("LOGO", "商家LOGO");
    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }

}
