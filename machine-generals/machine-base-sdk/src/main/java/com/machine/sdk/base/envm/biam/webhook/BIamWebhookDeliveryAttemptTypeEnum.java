package com.machine.sdk.base.envm.biam.webhook;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BIamWebhookDeliveryAttemptTypeEnum implements BaseEnum<BIamWebhookDeliveryAttemptTypeEnum, String> {
    NORMAL("NORMAL", "首次投递"),
    RETRY("RETRY", "重试"),
    PROBE("PROBE", "探测"),
    MANUAL("MANUAL", "人工触发");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
