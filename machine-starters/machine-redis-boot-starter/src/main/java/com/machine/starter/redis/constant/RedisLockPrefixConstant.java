package com.machine.starter.redis.constant;

/**
 * Redis 分布式锁 的前缀
 */
public class RedisLockPrefixConstant {

    public static class Iam {

        /**
         * 权限树
         */
        public static final String LOCK_IAM_PERMISSION_TREE = "lock:data:permission:tree:";

        /**
         * 用户基本信息
         */
        public static final String LOCK_IAM_USER_BASE = "lock:iam:user:base:";

        /**
         * 用户功能权限
         */
        public static final String LOCK_IAM_USER_FUNCTION_PERMISSION = "lock:iam:user:userFunctionPermission";

        /**
         * 用户app数据权限
         */
        public static final String LOCK_IAM_USER_APP_DATA_PERMISSION = "lock:iam:user:userAppDataPermission";

        /**
         * 用户app数据权限
         */
        public static final String LOCK_IAM_USER_MANAGE_DATA_PERMISSION = "lock:iam:user:userManageDataPermission";


        /**
         * 手机号登录短信验证码（获取验证码）
         */
        public static final String LOCK_IAM_AUTH_SMS_CAPTCHA_PHONE_LOGIN_GET_CAPTCHA =
                "lock:iam:auth:sms_captcha:phone_login_get_captcha:";

        /**
         * 手机号登录短信验证码（提交）
         */
        public static final String LOCK_IAM_AUTH_SMS_CAPTCHA_PHONE_LOGIN_SUBMIT =
                "lock:iam:auth:sms_captcha:phone_login_submit:";

        /**
         * 忘记密码短信验证码（获取验证码）
         */
        public static final String LOCK_IAM_AUTH_SMS_CAPTCHA_FORGET_PASSWORD_GET_CAPTCHA =
                "lock:iam:auth:sms_captcha:forget_password_get_captcha:";

        /**
         * 忘记密码短信验证码（修改密码）
         */
        public static final String LOCK_IAM_AUTH_SMS_CAPTCHA_FORGET_PASSWORD_UPDATE_PASSWORD =
                "lock:iam:auth:sms_captcha:forget_password_update_password:";

        /**
         * Auth2.0 客户端信息
         */
        public static final String LOCK_IAM_IDENTITY_AUTH2_REGISTERED_CLIENT = "lock:iam:identity:auth2RegisteredClient:";

        /**
         * Webhook事件分类树
         */
        public static final String LOCK_IAM_WEBHOOK_EVENT_CATEGORY_TREE = "lock:iam:webhookEventCategory:tree";

        /**
         * Webhook接收端
         */
        public static final String LOCK_IAM_WEBHOOK_ENDPOINT = "lock:iam:webhookEndpoint:";

        /**
         * Webhook接收端缓存 全局版本号
         */
        public static final String LOCK_IAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION = "lock:iam:webhookEndpoint:globalVersionKey";

    }

    public static class Data {

        /**
         * 区域树
         */
        public static final String LOCK_DATA_AREA_TREE = "lock:data:area:tree:";

        /**
         * 组织树
         */
        public static final String LOCK_DATA_ORGANIZATION_TREE = "lock:data:organization:tree:";

        /**
         * 素材分类
         */
        public static final String LOCK_DATA_MATERIAL_CATEGORY_TREE = "lock:data:materialCategory:tree";

        /**
         * 品牌分类
         */
        public static final String LOCK_DATA_BRAND_CATEGORY_TREE = "lock:data:brandCategory:tree";

        /**
         * 智能标签分类
         */
        public static final String LOCK_DATA_TAG_CATEGORY_TREE = "lock:data:tagCategory:tree:";

    }

    public static class Hrm {
        /**
         * 部门树
         */
        public static final String LOCK_HRM_DEPARTMENT_TREE = "lock:hrm:department:tree:";
    }

    public static class Scm {
        /**
         * 后台分类树
         */
        public static final String LOCK_SCM_BACK_CATEGORY_TREE = "lock:scm:backCategory:tree";

        /**
         * 前台分类树
         */
        public static final String LOCK_SCM_FRONT_CATEGORY_TREE = "lock:scm:frontCategory:tree";
    }

    public static class Search {

        /**
         * 品牌索引同步（按品牌ID加锁）
         */
        public static final String LOCK_SEARCH_BRAND_INDEX_SYNC = "lock:search:brand:index:sync:";

    }


}
