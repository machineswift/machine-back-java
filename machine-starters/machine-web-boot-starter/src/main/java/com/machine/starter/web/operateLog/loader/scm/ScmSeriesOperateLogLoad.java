package com.machine.starter.web.operateLog.loader.scm;

import com.machine.client.scm.category.IScmBackCategoryClient;
import com.machine.client.scm.category.dto.output.ScmBackCategoryListOutputDto;
import com.machine.client.scm.series.IScmSeriesClient;
import com.machine.client.scm.series.dto.output.ScmSeriesBackCategoryRelationOutputDto;
import com.machine.client.scm.series.dto.output.ScmSeriesDetailOutputDto;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 操作日志 SCM 模块-商品系列 业务快照加载器注册。
 */
@Slf4j
@Configuration
public class ScmSeriesOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IScmSeriesClient> scmSeriesClientProvider;

    private final ObjectProvider<IScmBackCategoryClient> scmBackCategoryClientProvider;

    public ScmSeriesOperateLogLoad(OperationLogLoaderRegistry registry,
                                   ObjectProvider<IScmSeriesClient> scmSeriesClientProvider,
                                   ObjectProvider<IScmBackCategoryClient> scmBackCategoryClientProvider) {
        super(registry);
        this.scmSeriesClientProvider = scmSeriesClientProvider;
        this.scmBackCategoryClientProvider = scmBackCategoryClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IScmSeriesClient scmSeriesClient = scmSeriesClientProvider.getIfAvailable();
        if (scmSeriesClient == null) {
            log.debug("未配置 IScmSeriesClient，跳过操作日志 SCM_SERIES 快照加载器注册");
            return;
        }

        IScmBackCategoryClient scmBackCategoryClient = scmBackCategoryClientProvider.getIfAvailable();
        // 修改系列（含关联后台分类）：快照包含系列字段与后台分类名称，便于 diff 阅读
        registry.register(ModuleEntityEnum.SCM_SERIES, "update",
                entityId -> loadSnapshot(scmSeriesClient, scmBackCategoryClient, entityId));
        // 删除系列：删除前加载快照，供 diff 记录被删对象
        registry.register(ModuleEntityEnum.SCM_SERIES, "deleteById",
                entityId -> loadSnapshot(scmSeriesClient, scmBackCategoryClient, entityId));
    }

    private SeriesSnapshot loadSnapshot(IScmSeriesClient seriesClient,
                                        IScmBackCategoryClient backCategoryClient,
                                        Object entityId) {
        if (entityId == null) {
            return null;
        }
        ScmSeriesDetailOutputDto detail = seriesClient.getById(new IdRequest(String.valueOf(entityId)));
        if (detail == null) {
            return null;
        }

        SeriesSnapshot snapshot = new SeriesSnapshot();
        snapshot.setBrandId(detail.getBrandId());
        snapshot.setCode(detail.getCode());
        snapshot.setName(detail.getName());
        snapshot.setStatus(detail.getStatus());
        snapshot.setSort(detail.getSort());
        snapshot.setFeatures(detail.getFeatures());
        snapshot.setBackCategoryList(buildBackCategoryList(backCategoryClient, detail.getBackCategoryItemList()));
        return snapshot;
    }

    private List<ScmBackCategorySnapshotItem> buildBackCategoryList(IScmBackCategoryClient backCategoryClient,
                                                         List<ScmSeriesBackCategoryRelationOutputDto> relationList) {
        if (relationList == null || relationList.isEmpty()) {
            return List.of();
        }

        Map<String, ScmBackCategoryListOutputDto> backCategoryMap =
                ScmSnapshotSupport.loadBackCategoryMap(backCategoryClient);
        List<ScmBackCategorySnapshotItem> itemList = new ArrayList<>(relationList.size());
        for (ScmSeriesBackCategoryRelationOutputDto relation : relationList) {
            ScmBackCategoryListOutputDto backCategory = backCategoryMap.get(relation.getBackCategoryId());
            ScmBackCategorySnapshotItem item = new ScmBackCategorySnapshotItem();
            item.setBackCategoryId(relation.getBackCategoryId());
            item.setBackCategoryCode(backCategory == null ? null : backCategory.getCode());
            item.setBackCategoryName(backCategory == null ? null : backCategory.getName());
            item.setSort(relation.getSort());
            itemList.add(item);
        }
        return itemList;
    }

    @Data
    public static class SeriesSnapshot {

        private String brandId;

        private String code;

        private String name;

        private StatusEnum status;

        private Long sort;

        private String features;

        private List<ScmBackCategorySnapshotItem> backCategoryList;
    }
}
