package com.machine.test.temp.hello;

import cn.hutool.json.JSONUtil;
import com.machine.sdk.base.tool.AESUtil;
import com.machine.sdk.self.domain.WebhookEventRequestBody;
import com.machine.sdk.self.domain.WebhookResponseBody;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("temp/hello")
public class CallBackController {

    private static final String secret = "enyAALFiSrgSH1odCXMS/XTJjbl2lRC1BWLSxFDYF0U=";

    @PostMapping("call_back")
    public <T> WebhookResponseBody callBack(@RequestBody String encryptBody) {
        Long timestamp = System.currentTimeMillis();
        log.info("应用接收到Webhook回调数据,encryptBody={}", JSONUtil.toJsonStr(encryptBody));

        String decrypt = AESUtil.decrypt(encryptBody, AESUtil.reconstructSecretKey(secret));
        var requestBody = JSONUtil.toBean(decrypt, WebhookEventRequestBody.class);

        /*
         * 处理业务逻辑 XXXX
         */

        WebhookResponseBody responseBody = new WebhookResponseBody();
        responseBody.setStatus(HttpStatus.OK.value());
        responseBody.setCode("SUCCESS");
        responseBody.setTimestamp(timestamp);
        responseBody.setTraceId(requestBody.getTraceId());

        log.info("应用成功处理Webhook回调数据,body={}", JSONUtil.toJsonStr(requestBody));
        return responseBody;
    }
}