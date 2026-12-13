package com.machine.starter.web.operateLog.loader.data;

import com.machine.client.data.merchant.IDataMerchantClient;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.starter.web.operateLog.loader.AbstractModuleOperateLogLoad;
import com.machine.starter.web.operateLog.loader.OperationLogLoaderRegistry;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class DataMerchantOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IDataMerchantClient> merchantClientProvider;

    public DataMerchantOperateLogLoad(OperationLogLoaderRegistry registry,
                                      ObjectProvider<IDataMerchantClient> merchantClientProvider) {
        super(registry);
        this.merchantClientProvider = merchantClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IDataMerchantClient merchantClient = merchantClientProvider.getIfAvailable();
        if (merchantClient == null) {
            log.debug("未配置 IDataMerchantClient，跳过操作日志 DATA_MERCHANT 快照加载器注册");
            return;
        }
        // 修改商家：返回商家详情对象，对比工具按字段对比
        registry.register(ModuleEntityEnum.DATA_MERCHANT, "update",
                entityId -> loadDetail(entityId, merchantClient::detail));
    }

}
