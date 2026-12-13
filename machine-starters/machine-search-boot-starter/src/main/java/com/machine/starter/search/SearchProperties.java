package com.machine.starter.search;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Data
@ConfigurationProperties(prefix = "machine.search")
public class SearchProperties {

    /**
     * ES 节点地址，多个使用逗号分隔
     */
    private List<String> uris;

    /**
     * 用户名（留空表示无认证）
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * API Key，优先级高于用户名密码
     */
    private String apiKey;

    /**
     * 索引命名前缀
     */
    private String indexPrefix = "machine";

    /**
     * 连接超时（毫秒）
     */
    private int connectTimeout = 3000;

    /**
     * 请求超时（毫秒）
     */
    private int socketTimeout = 30000;

    /**
     * 单页最大返回条数
     */
    private int maxPageSize = 500;

    /**
     * offset 分页上限，超过后使用 search_after 深分页
     */
    private int maxResultWindow = 10000;

    /**
     * 索引不存在时是否自动创建
     */
    private boolean autoCreateIndex = true;

    private Bulk bulk = new Bulk();

    private Query query = new Query();

    private Health health = new Health();

    @Data
    public static class Bulk {

        /**
         * 单次 bulk 批次大小
         */
        private int batchSize = 500;

        /**
         * 可重试错误的最大重试次数
         */
        private int maxRetries = 3;

        /**
         * 重试退避基数（毫秒）
         */
        private long retryBackoffMs = 200L;

        /**
         * 默认刷新策略：NONE / WAIT_UNTIL / IMMEDIATE
         */
        private String refreshPolicy = "NONE";

    }

    @Data
    public static class Query {

        /**
         * 默认是否精确统计总数
         */
        private boolean defaultTrackTotalHits = true;

        /**
         * 慢查询阈值（毫秒），小于等于 0 表示不记录
         */
        private long slowQueryThresholdMs = 500L;

    }

    @Data
    public static class Health {

        /**
         * 是否注册 ES 健康检查
         */
        private boolean enabled = true;

    }

}
