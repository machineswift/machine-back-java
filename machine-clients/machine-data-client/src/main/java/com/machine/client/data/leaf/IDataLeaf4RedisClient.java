package com.machine.client.data.leaf;

import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.envm.data.tag.ProfileSubjectTypeEnum;
import com.machine.sdk.base.envm.biam.organization.BIamOrganizationTypeEnum;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "machine-data-service", path = "machine-data-service/server/data/leaf_4_redis",
        configuration = OpenFeignMinTimeConfig.class)
public interface IDataLeaf4RedisClient {

    /**
     * 用户功能权限的redis动态key
     */
    @GetMapping("iam_user_functionPermission")
    String iamUserFunctionPermission();


    /**
     * 用户数据权限的redis动态key
     */
    @GetMapping("iam_user_dataPermission")
    String iamUserDataPermissionPermission();


    /**
     * 权限树数据的redis动态key
     */
    @GetMapping("iam_permission_tree")
    String iamPermissionTree();

    /**
     * 区域树数据的redis动态key
     */
    @GetMapping("data_area_tree")
    String dataAreaTree();

    /**
     * 部门树数据的redis动态key
     */
    @GetMapping("hrm_department_tree")
    String hrmDepartmentTree();

    /**
     * 素材分类树数据的redis动态key
     */
    @GetMapping("data_material_category_tree")
    String dataMaterialCategoryTree();

    /**
     * 品牌分类树数据的redis动态key
     */
    @GetMapping("data_brand_category_tree")
    String dataBrandCategoryTree();

    /**
     * 组织树数据的redis动态key
     */
    @GetMapping("data_organization_tree")
    String dataOrganizationTree(@RequestParam("type") BIamOrganizationTypeEnum type);

    /**
     * Webhook事件分类树数据的redis动态key
     */
    @GetMapping("iam_webhook_event_category_tree")
    String iamWebhookEventCategoryTree();

    /**
     * Webhook接收端缓存全局版本号的redis动态key
     */
    @GetMapping("iam_webhook_endpoint")
    String iamWebhookEndpoint();

    /**
     * 智能标签分类树数据的redis动态key
     */
    @GetMapping("data_tag_category_tree")
    String dataTagCategoryTree(@RequestParam("type") ProfileSubjectTypeEnum type);

    /**
     * 后台分类树数据的redis动态key
     */
    @GetMapping("scm_backCategory_tree")
    String scmBackCategoryTree();

    /**
     * 前台分类树数据的redis动态key
     */
    @GetMapping("scm_frontCategory_tree")
    String scmFrontCategoryTree();
}


