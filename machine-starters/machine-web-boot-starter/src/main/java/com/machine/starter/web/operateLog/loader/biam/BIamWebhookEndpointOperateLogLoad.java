package com.machine.starter.web.operateLog.loader.biam;

import com.machine.client.iam.biam.webhook.IBIamWebhookEndpointClient;
import com.machine.client.iam.biam.webhook.IBIamWebhookEventClient;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointSubscriptionOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventSimpleOutputDto;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookSubscriptionActionEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.starter.web.operateLog.loader.AbstractModuleOperateLogLoad;
import com.machine.starter.web.operateLog.loader.OperationLogLoaderRegistry;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 操作日志 BIAM_WEBHOOK_ENDPOINT 业务快照加载器注册。
 */
@Slf4j
@Configuration
public class BIamWebhookEndpointOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IBIamWebhookEndpointClient> webhookEndpointClientProvider;

    private final ObjectProvider<IBIamWebhookEventClient> webhookEventClientProvider;

    public BIamWebhookEndpointOperateLogLoad(
            OperationLogLoaderRegistry registry,
            ObjectProvider<IBIamWebhookEndpointClient> webhookEndpointClientProvider,
            ObjectProvider<IBIamWebhookEventClient> webhookEventClientProvider) {
        super(registry);
        this.webhookEndpointClientProvider = webhookEndpointClientProvider;
        this.webhookEventClientProvider = webhookEventClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IBIamWebhookEndpointClient client = webhookEndpointClientProvider.getIfAvailable();
        if (client == null) {
            log.debug("未配置 IBIamWebhookEndpointClient，跳过操作日志 BIAM_WEBHOOK_ENDPOINT 快照加载器注册");
            return;
        }

        // 修改接收端：返回接收端详情对象，对比工具按字段对比（不含签名密钥）
        registry.register(ModuleEntityEnum.BIAM_WEBHOOK_ENDPOINT, "update",
                entityId -> loadDetail(entityId, client::detail));

        // 删除接收端：删除前加载接收端详情快照，供 diff 记录被删对象
        registry.register(ModuleEntityEnum.BIAM_WEBHOOK_ENDPOINT, "delete",
                entityId -> loadDetail(entityId, client::detail));

        // 修改订阅关系：返回 订阅分类 + 事件编码/动作 快照对象（关系变更，携带编码便于审计）
        IBIamWebhookEventClient eventClient = webhookEventClientProvider.getIfAvailable();
        if (eventClient == null) {
            log.debug("未配置 IBIamWebhookEventClient，跳过操作日志 BIAM_WEBHOOK_ENDPOINT updateSubscription 快照加载器注册");
            return;
        }
        registry.register(ModuleEntityEnum.BIAM_WEBHOOK_ENDPOINT, "updateSubscription",
                entityId -> load4UpdateSubscription(client, eventClient, entityId));
    }

    /**
     * 修改订阅关系：快照由订阅分类ID与「事件编码(动作)」组成，避免 diff 里只有无意义的 ID。
     */
    private SubscriptionSnapshot load4UpdateSubscription(IBIamWebhookEndpointClient endpointClient,
                                                         IBIamWebhookEventClient eventClient,
                                                         Object entityId) {
        if (entityId == null) {
            return null;
        }
        BIamWebhookEndpointSubscriptionOutputDto subscription =
                endpointClient.detailSubscription(new IdRequest(String.valueOf(entityId)));
        if (subscription == null) {
            return null;
        }

        SubscriptionSnapshot snapshot = new SubscriptionSnapshot();
        Set<String> categoryIdSet = subscription.getCategoryIdSet();
        snapshot.setCategoryIdList(null == categoryIdSet
                ? List.of()
                : categoryIdSet.stream().sorted().toList());

        List<BIamWebhookEndpointSubscriptionOutputDto.EventSubscription> eventSubscriptions =
                subscription.getEventSubscriptions();
        if (eventSubscriptions == null || eventSubscriptions.isEmpty()) {
            snapshot.setEventList(List.of());
            return snapshot;
        }

        Map<String, BIamWebhookEventSimpleOutputDto> eventMap = loadEventMap(eventClient, eventSubscriptions);
        List<String> eventList = new ArrayList<>(eventSubscriptions.size());
        for (BIamWebhookEndpointSubscriptionOutputDto.EventSubscription eventSubscription : eventSubscriptions) {
            BIamWebhookEventSimpleOutputDto event = eventMap.get(eventSubscription.getEventId());
            String eventCode = null == event ? eventSubscription.getEventId() : event.getCode();
            eventList.add(eventCode + "(" + actionMessage(eventSubscription.getAction()) + ")");
        }
        // 排序保证前后快照可比，避免顺序变化引起的伪差异
        eventList.sort(String::compareTo);
        snapshot.setEventList(eventList);
        return snapshot;
    }

    private Map<String, BIamWebhookEventSimpleOutputDto> loadEventMap(
            IBIamWebhookEventClient eventClient,
            List<BIamWebhookEndpointSubscriptionOutputDto.EventSubscription> eventSubscriptions) {
        Set<String> eventIdSet = new HashSet<>(eventSubscriptions.size());
        for (BIamWebhookEndpointSubscriptionOutputDto.EventSubscription eventSubscription : eventSubscriptions) {
            if (eventSubscription.getEventId() != null) {
                eventIdSet.add(eventSubscription.getEventId());
            }
        }
        if (eventIdSet.isEmpty()) {
            return Map.of();
        }
        Map<String, BIamWebhookEventSimpleOutputDto> eventMap =
                eventClient.mapByIdSet(new IdSetRequest(eventIdSet));
        return null == eventMap ? Map.of() : eventMap;
    }

    private String actionMessage(BIamWebhookSubscriptionActionEnum action) {
        return null == action ? "" : action.getMessage();
    }

    @Data
    public static class SubscriptionSnapshot {

        private List<String> categoryIdList;

        private List<String> eventList;

    }
}
