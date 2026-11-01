package com.machine.client.iam.biam.webhook.dto.input;

import com.machine.sdk.base.envm.biam.webhook.BIamWebhookSubscriptionActionEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class BIamWebhookEndpointUpdateSubscriptionInputDto {

    @NotBlank(message = "id不能为空")
    private String id;

    @Valid
    @NotNull(message = "事件订阅不能为空")
    @Schema(description = "事件订阅集合（全量覆盖，空集合表示取消全部事件订阅）")
    private List<EventSubscription> eventSubscriptions;

    @NotNull(message = "订阅分类不能为空")
    @Schema(description = "订阅分类id集合（全量覆盖，空集合表示取消全部分类订阅）")
    private Set<String> categoryIdSet;

    @Data
    public static class EventSubscription {

        @NotBlank(message = "事件id不能为空")
        private String eventId;

        @NotNull(message = "订阅动作不能为空")
        private BIamWebhookSubscriptionActionEnum action;
    }
}
