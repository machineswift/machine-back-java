package com.machine.sdk.base.envm.base;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 模块实体
 */
@Getter
@AllArgsConstructor
public enum ModuleEntityEnum implements BaseEnum<ModuleEntityEnum, String> {
    /**
     * BIAM
     */
    BIAM_USER("BIAM_USER", "用户"),
    BIAM_ROLE("BIAM_ROLE", "角色"),
    BIAM_PERMISSION("BIAM_PERMISSION", "菜单"),
    BIAM_ORGANIZATION("BIAM_ORGANIZATION", "组织"),
    BIAM_WEBHOOK_EVENT_CATEGORY("BIAM_WEBHOOK_EVENT_CATEGORY", "Webhook事件分类"),
    BIAM_WEBHOOK_EVENT("BIAM_WEBHOOK_EVENT", "Webhook事件"),
    BIAM_WEBHOOK_ENDPOINT("BIAM_WEBHOOK_ENDPOINT", "Webhook接收端"),
    BIAM_WEBHOOK_DELIVERY_TASK("BIAM_WEBHOOK_DELIVERY_TASK", "Webhook投递任务"),
    BIAM_WEBHOOK_CIRCUIT_BREAKER("BIAM_WEBHOOK_CIRCUIT_BREAKER", "Webhook熔断器"),
    BIAM_WEBHOOK_MONITOR("BIAM_WEBHOOK_MONITOR", "Webhook运行监控"),
    BIAM_AUTH2_CLIENT("BIAM_AUTH2_CLIENT", "认证客户端"),
    BIAM_USER_LOGIN_LOG("BIAM_USER_LOGIN_LOG", "登录日志"),
    BIAM_USER_ACCESS_LOG("BIAM_USER_ACCESS_LOG", "访问日志"),
    BIAM_OPERATION_LOG("BIAM_OPERATION_LOG", "操作日志"),

    /**
     * DATA
     */
    DATA_MATERIAL("DATA_MATERIAL", "素材管理"),
    DATA_MATERIAL_CATEGORY("DATA_MATERIAL_CATEGORY", "素材分类"),
    DATA_DOWNLOAD("DATA_DOWNLOAD", "下载中心"),
    DATA_BRAND("DATA_BRAND", "品牌"),
    DATA_BRAND_CATEGORY("DATA_BRAND_CATEGORY", "品牌分类"),
    DATA_SHOP("DATA_SHOP", "门店"),
    DATA_AREA("DATA_AREA", "区域"),
    DATA_TAG("DATA_TAG", "标签"),
    DATA_TAG_CATEGORY("DATA_TAG_CATEGORY", "标签分类"),
    DATA_TAG_OPTION("DATA_TAG_OPTION", "标签选项"),
    DATA_ATTACHMENT("DATA_ATTACHMENT", "附件"),
    DATA_FRANCHISEE("DATA_FRANCHISEE", "加盟商"),
    DATA_MESSAGE("DATA_MESSAGE", "站内消息"),
    DATA_MESSAGE_TEMPLATE("DATA_MESSAGE_TEMPLATE", "消息模版"),
    DATA_SUPPLIER("DATA_SUPPLIER", "供应商"),
    DATA_MERCHANT("DATA_MERCHANT", "商家"),
    DATA_MERCHANT_QUALIFICATION("DATA_MERCHANT_QUALIFICATION", "商家资质"),
    DATA_MERCHANT_SETTLEMENT("DATA_MERCHANT_SETTLEMENT", "商家结算账户"),

    /**
     * HRM
     */
    HRM_DEPARTMENT("HRM_DEPARTMENT", "部门"),
    HRM_EMPLOYEE("HRM_EMPLOYEE", "员工"),
    HRM_JOB_POST("HRM_JOB_POST", "职务"),

    /**
     * SCM
     */
    SCM_CATEGORY("SCM_CATEGORY", "商品分类"),
    SCM_BACK_CATEGORY("SCM_BACK_CATEGORY", "后台分类"),
    SCM_FRONT_CATEGORY("SCM_FRONT_CATEGORY", "前台分类"),
    SCM_ATTRIBUTE("SCM_ATTRIBUTE", "属性"),
    SCM_BRAND_CONFIG("SCM_BRAND_CONFIG", "品牌配置"),
    SCM_SERIES("SCM_SERIES", "商品系列"),
    SCM_ATTRIBUTE_GROUP("SCM_ATTRIBUTE_GROUP", "属性分组"),
    SCM_ATTRIBUTE_VALUE("SCM_ATTRIBUTE_VALUE", "属性值"),
    SCM_SPU("SCM_SPU", "SPU"),
    SCM_PRODUCT("SCM_PRODUCT", "商品"),
    SCM_SKU("SCM_SKU", "SKU"),
    SCM_FREIGHT_TEMPLATE("SCM_FREIGHT_TEMPLATE", "运费模板"),

    /**
     * CRM
     */
    CRM_CUSTOMER("CRM_CUSTOMER", "客户"),
    CRM_MEMBER("CRM_MEMBER", "会员"),

    /**
     * AI
     */
    AI_MODEL("AI_MODEL", "模型"),
    AI_PROVIDER("AI_PROVIDER", "厂商");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
