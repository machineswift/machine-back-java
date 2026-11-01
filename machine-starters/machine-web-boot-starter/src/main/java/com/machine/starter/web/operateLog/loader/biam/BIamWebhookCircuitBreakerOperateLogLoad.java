package com.machine.starter.web.operateLog.loader.biam;

import com.machine.client.iam.biam.webhook.IBIamWebhookCircuitBreakerClient;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerDetailOutputDto;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookCircuitBreakerStateEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.starter.web.operateLog.loader.AbstractModuleOperateLogLoad;
import com.machine.starter.web.operateLog.loader.OperationLogLoaderRegistry;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;

/**
 * 操作日志 BIAM_WEBHOOK_CIRCUIT_BREAKER 业务快照加载器注册。
 */
@Slf4j
@Configuration
public class BIamWebhookCircuitBreakerOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IBIamWebhookCircuitBreakerClient> webhookCircuitBreakerClientProvider;

    public BIamWebhookCircuitBreakerOperateLogLoad(
            OperationLogLoaderRegistry registry,
            ObjectProvider<IBIamWebhookCircuitBreakerClient> webhookCircuitBreakerClientProvider) {
        super(registry);
        this.webhookCircuitBreakerClientProvider = webhookCircuitBreakerClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IBIamWebhookCircuitBreakerClient client = webhookCircuitBreakerClientProvider.getIfAvailable();
        if (client == null) {
            log.debug("未配置 IBIamWebhookCircuitBreakerClient，跳过操作日志 BIAM_WEBHOOK_CIRCUIT_BREAKER 快照加载器注册");
            return;
        }

        // 提前探测：快照记录熔断状态流转（OPEN → HALF_OPEN）
        registry.register(ModuleEntityEnum.BIAM_WEBHOOK_CIRCUIT_BREAKER, "circuitBreakerProbe",
                entityId -> loadCircuitState(client, entityId));

        // 人工重新熔断：快照记录熔断状态流转（HALF_OPEN → OPEN）
        registry.register(ModuleEntityEnum.BIAM_WEBHOOK_CIRCUIT_BREAKER, "circuitBreakerOpen",
                entityId -> loadCircuitState(client, entityId));
    }

    /**
     * 熔断状态快照：只保留审计关注的状态与计数，版本号每次流转都会变化，不纳入快照避免噪音。
     */
    private CircuitStateSnapshot loadCircuitState(IBIamWebhookCircuitBreakerClient client,
                                                  Object entityId) {
        if (entityId == null) {
            return null;
        }
        BIamWebhookCircuitBreakerDetailOutputDto detail =
                client.detail(new IdRequest(String.valueOf(entityId)));
        if (detail == null) {
            return null;
        }
        CircuitStateSnapshot snapshot = new CircuitStateSnapshot();
        snapshot.setCircuitState(detail.getCircuitState());
        snapshot.setOpenedAt(detail.getOpenedAt());
        snapshot.setOpenCount(detail.getOpenCount());
        snapshot.setConsecutiveFailures(detail.getConsecutiveFailures());
        return snapshot;
    }

    @Data
    public static class CircuitStateSnapshot {

        private BIamWebhookCircuitBreakerStateEnum circuitState;

        private Long openedAt;

        private Integer openCount;

        private Integer consecutiveFailures;

    }
}
