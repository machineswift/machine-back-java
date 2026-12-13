package com.machine.starter.search.index.brand;

import com.machine.starter.search.index.IndexDefinition;

import java.time.Duration;

/**
 * 品牌索引定义与相关常量。
 */
public final class BrandIndexDefinition {

    /**
     * 逻辑索引名
     */
    public static final String INDEX_NAME = "brand_search";

    /**
     * 索引定义资源路径
     */
    public static final String MAPPING_LOCATION = "search/brand-index-mapping.json";

    /**
     * 品牌索引定义
     */
    public static final IndexDefinition DEFINITION = new IndexDefinition(INDEX_NAME, MAPPING_LOCATION);

    /**
     * 对账扫描排序字段
     */
    public static final String SORT_FIELD_BRAND_ID = "brandId";

    /**
     * 单次查询最大返回条数
     */
    public static final int MAX_PAGE_SIZE = 500;

    /**
     * 对账扫描批次大小
     */
    public static final int SCAN_SIZE = 500;

    /**
     * 孤儿文档删除批次大小
     */
    public static final int DELETE_BATCH_SIZE = 500;

    /**
     * PIT 保留时长
     */
    public static final Duration PIT_KEEP_ALIVE_DURATION = Duration.ofMinutes(5);

    private BrandIndexDefinition() {
    }

}
