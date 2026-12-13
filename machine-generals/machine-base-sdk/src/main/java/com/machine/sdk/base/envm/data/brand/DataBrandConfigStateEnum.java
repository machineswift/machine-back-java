package com.machine.sdk.base.envm.data.brand;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DataBrandConfigStateEnum implements BaseEnum<DataBrandConfigStateEnum, String> {

    /** 不限 */
    ANY("ANY", "不限"),
    /** 已配置 */
    CONFIGURED("CONFIGURED", "已配置"),
    /** 未配置 */
    UNCONFIGURED("UNCONFIGURED", "未配置");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
