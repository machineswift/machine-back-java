package com.machine.sdk.base.envm.biam.webhook;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BIamWebhookSubscriptionActionEnum implements BaseEnum<BIamWebhookSubscriptionActionEnum, String> {
    SUBSCRIBE("SUBSCRIBE", "订阅"),
    UNSUBSCRIBE("UNSUBSCRIBE", "取消订阅");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
