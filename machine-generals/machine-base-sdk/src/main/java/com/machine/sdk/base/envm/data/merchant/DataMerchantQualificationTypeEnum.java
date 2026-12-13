package com.machine.sdk.base.envm.data.merchant;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 商家资质类型
 */
@Getter
@AllArgsConstructor
public enum DataMerchantQualificationTypeEnum implements BaseEnum<DataMerchantQualificationTypeEnum, String> {
    /** 营业执照 */
    BUSINESS_LICENSE("BUSINESS_LICENSE", "营业执照"),
    /** 食品经营许可证 */
    FOOD_LICENSE("FOOD_LICENSE", "食品经营许可证"),
    /** 品牌授权 */
    BRAND_AUTHORIZATION("BRAND_AUTHORIZATION", "品牌授权"),
    /** 其他 */
    OTHER("OTHER", "其他");
    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }

}
