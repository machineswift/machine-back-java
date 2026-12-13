package com.machine.starter.web.operateLog.loader.scm;

import com.machine.client.scm.product.IScmSkuClient;
import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
import com.machine.client.scm.product.dto.output.ScmSkuOutputDto;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.starter.web.operateLog.loader.AbstractModuleOperateLogLoad;
import com.machine.starter.web.operateLog.loader.OperationLogLoaderRegistry;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 操作日志 SCM 模块-SKU 业务快照加载器注册。
 */
@Slf4j
@Configuration
public class ScmSkuOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IScmSkuClient> scmSkuClientProvider;

    public ScmSkuOperateLogLoad(OperationLogLoaderRegistry registry,
                                ObjectProvider<IScmSkuClient> scmSkuClientProvider) {
        super(registry);
        this.scmSkuClientProvider = scmSkuClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IScmSkuClient scmSkuClient = scmSkuClientProvider.getIfAvailable();
        if (scmSkuClient != null) {
            // 批量新增/修改SKU：实体ID为商品ID，快照为该商品下的SKU列表，diff 出新增/删除/变更的规格
            registry.register(ModuleEntityEnum.SCM_SKU, "batchCreate",
                    productId -> load4SkuMapByProductId(scmSkuClient, productId));
            // 批量删除SKU：实体ID为商品ID，快照为该商品下的SKU列表，diff 记录被删规格
            registry.register(ModuleEntityEnum.SCM_SKU, "batchDelete",
                    productId -> load4SkuMapByProductId(scmSkuClient, productId));
            registry.register(ModuleEntityEnum.SCM_SKU, "batchUpdate",
                    productId -> load4SkuMapByProductId(scmSkuClient, productId));
            // 修改单个SKU：快照为SKU详情
            registry.register(ModuleEntityEnum.SCM_SKU, "update",
                    entityId -> loadDetail(entityId, scmSkuClient::getById));
            // 修改单个SKU附件：快照为SKU详情
            registry.register(ModuleEntityEnum.SCM_SKU, "updateMedia",
                    entityId -> loadDetail(entityId, scmSkuClient::getById));
            // 启用/禁用SKU：快照为SKU详情，diff 记录状态变化
            registry.register(ModuleEntityEnum.SCM_SKU, "updateStatus",
                    entityId -> loadDetail(entityId, scmSkuClient::getById));
        } else {
            log.debug("未配置 IScmSkuClient，跳过操作日志 SCM_SKU 快照加载器注册");
        }
    }

    /**
     * 按商品ID加载SKU列表快照（批量新增/修改的商品维度快照）。
     * <p>
     * 以 SKU ID 为 key 返回 Map，JaVers 才能按身份识别新增/删除/变更；
     * 直接返回 List 时 JaVers 按位置匹配，中间增删会导致后续 SKU 全部误判为变更。
     * 快照只保留批量接口可维护的字段，剔除附件/商品冗余信息，避免 diff 体量过大。
     */
    private Map<String, SkuSnapshot> load4SkuMapByProductId(IScmSkuClient scmSkuClient,
                                                            Object productId) {
        if (productId == null) {
            return null;
        }
        List<ScmSkuOutputDto> skuList = scmSkuClient.listByProductId(new IdRequest(String.valueOf(productId)));
        if (skuList == null) {
            return null;
        }

        Map<String, SkuSnapshot> skuMap = new LinkedHashMap<>(skuList.size());
        for (ScmSkuOutputDto sku : skuList) {
            if (sku == null || sku.getId() == null) {
                continue;
            }
            skuMap.put(sku.getId(), toSnapshot(sku));
        }
        return skuMap;
    }

    private SkuSnapshot toSnapshot(ScmSkuOutputDto sku) {
        SkuSnapshot snapshot = new SkuSnapshot();
        snapshot.setCode(sku.getCode());
        snapshot.setName(sku.getName());
        snapshot.setBarcode(sku.getBarcode());
        snapshot.setSalePrice(sku.getSalePrice());
        snapshot.setMarketPrice(sku.getMarketPrice());
        snapshot.setCostPrice(sku.getCostPrice());
        snapshot.setWeight(sku.getWeight());
        snapshot.setVolume(sku.getVolume());
        snapshot.setStatus(sku.getStatus());
        snapshot.setSort(sku.getSort());
        snapshot.setAttributeValueList(sku.getAttributeValueList());
        return snapshot;
    }

    @Data
    public static class SkuSnapshot {

        private String code;

        private String name;

        private String barcode;

        private BigDecimal salePrice;

        private BigDecimal marketPrice;

        private BigDecimal costPrice;

        private BigDecimal weight;

        private BigDecimal volume;

        private StatusEnum status;

        private Long sort;

        private List<ScmAttributeValueItemDto> attributeValueList;
    }
}
