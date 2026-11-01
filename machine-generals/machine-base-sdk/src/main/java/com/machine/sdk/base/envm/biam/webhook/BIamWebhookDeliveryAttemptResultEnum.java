package com.machine.sdk.base.envm.biam.webhook;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BIamWebhookDeliveryAttemptResultEnum implements BaseEnum<BIamWebhookDeliveryAttemptResultEnum, String> {
    RUNNING("RUNNING", "执行中"),
    SUCCESS("SUCCESS", "成功"),
    FAILED("FAILED", "失败"),
    TIMEOUT("TIMEOUT", "超时"),
    SKIPPED("SKIPPED", "跳过");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
