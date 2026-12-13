package com.machine.client.iam.biam.webhook.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookSubscriptionActionEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Webhook 接收端缓存数据
 */
@Data
@Schema
@NoArgsConstructor
public class BIamWebhookEndpointCacheOutputDto {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "接收端编码")
    private String code;

    @Schema(description = "接收端名称")
    private String name;

    @Schema(description = "状态")
    private StatusEnum status;

    @Schema(description = "是否人工暂停投递")
    private Boolean pauseFlag;

    @Schema(description = "关联 OAuth2 客户端ID")
    private String clientId;

    @Schema(description = "Webhook 接收地址")
    private String endpointUrl;

    @Schema(description = "签名密钥")
    private String endpointSecret;

    @Schema(description = "重试策略（JSON）")
    private Object retryPolicy;

    @Schema(description = "订阅事件集合")
    private List<EventSubscription> eventSubscriptions;

    @Data
    @Schema
    @NoArgsConstructor
    public static class EventSubscription {

        @Schema(description = "事件ID")
        private String eventId;

        @Schema(description = "事件编码")
        private String code;

        @Schema(description = "事件名称")
        private String name;

        @Schema(description = "订阅动作（BIamWebhookSubscriptionActionEnum）")
        private BIamWebhookSubscriptionActionEnum action;

    }

}
