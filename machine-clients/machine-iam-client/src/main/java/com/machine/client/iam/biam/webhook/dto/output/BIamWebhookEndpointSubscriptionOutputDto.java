package com.machine.client.iam.biam.webhook.dto.output;

import com.machine.sdk.base.envm.biam.webhook.BIamWebhookSubscriptionActionEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookEndpointSubscriptionOutputDto {

    @Schema(description = "订阅分类id集合")
    private Set<String> categoryIdSet;

    @Schema(description = "订阅事件集合")
    private List<EventSubscription> eventSubscriptions;

    @Data
    @Schema
    @NoArgsConstructor
    public static class EventSubscription {

        @Schema(description = "事件ID")
        private String eventId;

        @Schema(description = "订阅动作（BIamWebhookSubscriptionActionEnum）")
        private BIamWebhookSubscriptionActionEnum action;
    }
}
