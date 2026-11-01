package com.machine.sdk.base.envm.biam.webhook;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BIamWebhookDeliveryTaskStatusEnum implements BaseEnum<BIamWebhookDeliveryTaskStatusEnum, String> {
    PENDING("PENDING", "待投递"),
    SUCCESS("SUCCESS", "成功"),
    FAILED("FAILED", "失败"),
    EXPIRED("EXPIRED", "已过期"),
    CANCELED("CANCELED", "已取消"),
    /**
     * 接收端不可投递（暂停/禁用/未配置密钥/熔断档位耗尽）导致的中断，接收端恢复后可自动续投
     */
    PAUSED("PAUSED", "已暂停");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
