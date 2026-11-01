package com.machine.sdk.base.envm.biam.webhook;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Webhook 运行监控趋势统计粒度
 */
@Getter
@AllArgsConstructor
public enum BIamWebhookMonitorIntervalEnum implements BaseEnum<BIamWebhookMonitorIntervalEnum, String> {
    MINUTE("MINUTE", "分钟", 60 * 1000L),
    HOUR("HOUR", "小时", 60 * 60 * 1000L),
    DAY("DAY", "天", 24 * 60 * 60 * 1000L);

    private final String code;
    private final String message;
    private final long millis;

    @Override
    public String getName() {
        return this.name();
    }
}