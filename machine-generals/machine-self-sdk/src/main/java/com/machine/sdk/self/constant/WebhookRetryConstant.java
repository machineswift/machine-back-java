package com.machine.sdk.self.constant;

/**
 * Webhook 投递重试策略
 * <p>
 * 首次投递失败后按固定档位退避重试：5秒、5分钟、30分钟、2小时、4小时、8小时、12小时、24小时，
 * 共 9 次尝试（1 次首次投递 + 8 次重试）。
 */
public class WebhookRetryConstant {

    /**
     * 重试间隔（秒），下标 0 表示第 1 次尝试失败后的等待时间
     */
    public static final long[] RETRY_INTERVAL_SECONDS = {
            5L,
            5 * 60L,
            30 * 60L,
            2 * 60 * 60L,
            4 * 60 * 60L,
            8 * 60 * 60L,
            12 * 60 * 60L,
            24 * 60 * 60L
    };

    private WebhookRetryConstant() {
    }

}
