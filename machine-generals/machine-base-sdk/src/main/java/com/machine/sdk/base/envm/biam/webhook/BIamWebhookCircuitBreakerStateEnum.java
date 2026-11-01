package com.machine.sdk.base.envm.biam.webhook;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BIamWebhookCircuitBreakerStateEnum implements BaseEnum<BIamWebhookCircuitBreakerStateEnum, String> {
    CLOSED("CLOSED", "关闭"),
    OPEN("OPEN", "打开"),
    HALF_OPEN("HALF_OPEN", "半开");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
