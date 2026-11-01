package com.machine.sdk.self.client;

import cn.hutool.json.JSONUtil;
import com.machine.sdk.base.model.dto.data.WebhookInfoDto;
import com.machine.sdk.base.tool.AESUtil;
import com.machine.sdk.self.domain.WebhookEventRequestBody;
import com.machine.sdk.self.domain.WebhookResponseBody;
import com.machine.sdk.self.util.SelfOkHttpUtil;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;

@Slf4j
public class WebhookClient {

    /**
     * 调用对应  oauth2_registered_client 的回调地址
     */
    public static <T> WebhookResponseBody callBack(OkHttpClient okHttpClient,
                                                   WebhookInfoDto webhookInfo,
                                                   WebhookEventRequestBody<T> requestBody) {
        requestBody.setTraceId(TraceContext.traceId());
        String strBody = JSONUtil.toJsonStr(requestBody);
        String encryptStrBody = AESUtil.encrypt(strBody, AESUtil.reconstructSecretKey(webhookInfo.getSecret()));
        // 载荷为业务敏感数据，日志只保留链路信息与长度
        log.info("Webhook调用应用接口开始，url={} traceId={} payloadLength={}",
                webhookInfo.getCallBackUrl(), requestBody.getTraceId(), strBody.length());
        long startTime = System.currentTimeMillis();
        String responseContent = SelfOkHttpUtil.responseContentByPost(okHttpClient, webhookInfo.getCallBackUrl(), encryptStrBody);
        log.info("Webhook调用应用接口结束，executeTime={},responseContent={}",
                (System.currentTimeMillis() - startTime), responseContent);

        return JSONUtil.toBean(responseContent, WebhookResponseBody.class);
    }

}
