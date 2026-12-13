package com.machine.sdk.base.envm.search.brand;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BrandIndexDomainEnum implements BaseEnum<BrandIndexDomainEnum, String> {

    DATA("DATA", "品牌主数据域"),
    SCM("SCM", "SCM 品牌配置域");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
