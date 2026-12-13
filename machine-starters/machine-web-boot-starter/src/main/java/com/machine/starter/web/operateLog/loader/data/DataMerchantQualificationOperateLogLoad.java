package com.machine.starter.web.operateLog.loader.data;

import com.machine.client.data.merchant.IDataMerchantQualificationClient;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.starter.web.operateLog.loader.AbstractModuleOperateLogLoad;
import com.machine.starter.web.operateLog.loader.OperationLogLoaderRegistry;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class DataMerchantQualificationOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IDataMerchantQualificationClient> qualificationClientProvider;

    public DataMerchantQualificationOperateLogLoad(OperationLogLoaderRegistry registry,
                                                   ObjectProvider<IDataMerchantQualificationClient> qualificationClientProvider) {
        super(registry);
        this.qualificationClientProvider = qualificationClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IDataMerchantQualificationClient qualificationClient = qualificationClientProvider.getIfAvailable();
        if (qualificationClient == null) {
            log.debug("未配置 IDataMerchantQualificationClient，跳过操作日志 DATA_MERCHANT_QUALIFICATION 快照加载器注册");
            return;
        }
        // 修改商家资质：返回资质详情对象，对比工具按字段对比
        registry.register(ModuleEntityEnum.DATA_MERCHANT_QUALIFICATION, "update",
                entityId -> loadDetail(entityId, qualificationClient::detail));
    }

}
