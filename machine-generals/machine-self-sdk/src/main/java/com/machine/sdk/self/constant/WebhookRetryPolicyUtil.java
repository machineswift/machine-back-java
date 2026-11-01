package com.machine.sdk.self.constant;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import java.util.Collection;

/**
 * Webhook 重试策略解析
 * <p>
 * 接收端可配置 retryPolicy（JSON），支持两种写法：
 * <pre>
 * {"intervals":[5,300,1800]}         // 秒级档位
 * {"intervals":["5s","5m","2h"]}     // 带单位：s/m/h/d
 * </pre>
 * 未配置或解析失败时回退到 {@link WebhookRetryConstant}。
 */
public class WebhookRetryPolicyUtil {

    private static final String INTERVALS_KEY = "intervals";

    private WebhookRetryPolicyUtil() {
    }

    /**
     * 第 attemptNo 次尝试失败后的重试间隔（秒），无可用档位返回 null
     */
    public static Long retryIntervalSeconds(Object retryPolicy,
                                            int attemptNo) {
        long[] intervals = parseIntervals(retryPolicy);
        if (attemptNo < 1 || attemptNo > intervals.length) {
            return null;
        }
        return intervals[attemptNo - 1];
    }

    private static long[] parseIntervals(Object retryPolicy) {
        if (null == retryPolicy) {
            return WebhookRetryConstant.RETRY_INTERVAL_SECONDS;
        }

        try {
            JSONArray intervals = resolveIntervals(retryPolicy);
            if (CollectionUtil.isEmpty(intervals)) {
                return WebhookRetryConstant.RETRY_INTERVAL_SECONDS;
            }

            long[] result = new long[intervals.size()];
            for (int i = 0; i < intervals.size(); i++) {
                Long seconds = toSeconds(intervals.getStr(i));
                if (null == seconds || seconds <= 0) {
                    return WebhookRetryConstant.RETRY_INTERVAL_SECONDS;
                }
                result[i] = seconds;
            }
            return result;
        } catch (Exception e) {
            return WebhookRetryConstant.RETRY_INTERVAL_SECONDS;
        }
    }

    /**
     * 兼容两种落库格式：{"intervals":[5,300]} 与裸数组 [5,300]
     */
    private static JSONArray resolveIntervals(Object retryPolicy) {
        if (retryPolicy instanceof JSONArray jsonArray) {
            return jsonArray;
        }
        if (retryPolicy instanceof Collection<?> collection) {
            return JSONUtil.parseArray(collection);
        }
        JSONObject policy = retryPolicy instanceof JSONObject jsonObject
                ? jsonObject
                : JSONUtil.parseObj(retryPolicy);
        return policy.getJSONArray(INTERVALS_KEY);
    }

    private static Long toSeconds(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }

        String text = value.trim().toLowerCase();
        long multiplier = 1L;
        if (text.endsWith("s")) {
            text = text.substring(0, text.length() - 1);
        } else if (text.endsWith("m")) {
            text = text.substring(0, text.length() - 1);
            multiplier = 60L;
        } else if (text.endsWith("h")) {
            text = text.substring(0, text.length() - 1);
            multiplier = 60L * 60;
        } else if (text.endsWith("d")) {
            text = text.substring(0, text.length() - 1);
            multiplier = 24L * 60 * 60;
        }

        try {
            return Long.parseLong(text.trim()) * multiplier;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
