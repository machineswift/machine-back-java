package com.machine.app.xxljob.job.search;

import com.machine.client.search.brand.ISearchBrandClient;
import com.machine.sdk.base.context.AppContextHolder;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.machine.sdk.base.constant.ContextConstant.SYSTEM_USER_ID;

/**
 * 品牌搜索索引维护任务。
 */
@Slf4j
@Component
public class BrandIndexXxJob {

    @Autowired
    private ISearchBrandClient searchBrandClient;

    /**
     * 定时对账（推荐：每天）。
     */
    @XxlJob("BrandIndexReconcileJobHandler")
    public void brandIndexReconcileJobHandler() {
        AppContextHolder.getContext().setUserId(SYSTEM_USER_ID);
        XxlJobHelper.log("XXL-JOB, 品牌索引对账开始");
        try {
            searchBrandClient.reconcile();
            XxlJobHelper.log("XXL-JOB, 品牌索引对账成功");
        } finally {
            AppContextHolder.getContext().clear();
        }
    }

}
