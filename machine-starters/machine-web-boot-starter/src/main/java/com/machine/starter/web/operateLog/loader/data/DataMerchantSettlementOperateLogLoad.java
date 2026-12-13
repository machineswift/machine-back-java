package com.machine.starter.web.operateLog.loader.data;

import com.machine.client.data.merchant.IDataMerchantSettlementClient;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.starter.web.operateLog.loader.AbstractModuleOperateLogLoad;
import com.machine.starter.web.operateLog.loader.OperationLogLoaderRegistry;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class DataMerchantSettlementOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IDataMerchantSettlementClient> settlementClientProvider;

    public DataMerchantSettlementOperateLogLoad(OperationLogLoaderRegistry registry,
                                                ObjectProvider<IDataMerchantSettlementClient> settlementClientProvider) {
        super(registry);
        this.settlementClientProvider = settlementClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IDataMerchantSettlementClient settlementClient = settlementClientProvider.getIfAvailable();
        if (settlementClient == null) {
            log.debug("未配置 IDataMerchantSettlementClient，跳过操作日志 DATA_MERCHANT_SETTLEMENT 快照加载器注册");
            return;
        }
        // 修改商家结算账户：返回结算账户详情对象，对比工具按字段对比
        registry.register(ModuleEntityEnum.DATA_MERCHANT_SETTLEMENT, "update",
                entityId -> loadDetail(entityId, settlementClient::detail));
    }

}
