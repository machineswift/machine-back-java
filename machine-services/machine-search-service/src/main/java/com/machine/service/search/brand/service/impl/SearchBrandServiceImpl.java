package com.machine.service.search.brand.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.machine.client.data.brand.IDataBrandClient;
import com.machine.client.data.brand.dto.input.DataBrandIndexDocQueryInputDto;
import com.machine.client.data.brand.dto.output.DataBrandIndexDocOutputDto;
import com.machine.client.data.brand.dto.output.DataBrandIndexDocPageOutputDto;
import com.machine.client.search.brand.dto.input.BrandDataCondition;
import com.machine.client.search.brand.dto.input.BrandSearchPageInputDto;
import com.machine.client.search.brand.dto.input.ScmBrandCondition;
import com.machine.client.search.brand.dto.output.BrandSearchDocOutputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.brand.DataBrandConfigStateEnum;
import com.machine.sdk.base.envm.search.brand.BrandIndexDomainEnum;
import com.machine.sdk.base.exception.search.SearchBusinessException;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.search.brand.service.ISearchBrandService;
import com.machine.starter.mq.producer.DataBrandIndexEventPublisher;
import com.machine.starter.redis.cache.data.RedisDataBrandCategoryCache;
import com.machine.starter.redis.cache.scm.RedisScmBackCategoryCache;
import com.machine.starter.search.SearchProperties;
import com.machine.starter.search.exception.SearchException;
import com.machine.starter.search.index.IndexCoordinates;
import com.machine.starter.search.index.brand.BrandIndexDefinition;
import com.machine.starter.search.index.brand.BrandIndexManager;
import com.machine.starter.search.query.SearchAfterCodec;
import com.machine.starter.search.query.SearchConditions;
import com.machine.starter.search.query.SearchQuery;
import com.machine.starter.search.search.SearchPageResult;
import com.machine.starter.search.search.SearchTemplate;
import com.machine.starter.search.sync.IndexSyncTemplate;
import com.machine.starter.search.sync.ReconcileTemplate;
import com.machine.starter.search.sync.RefreshPolicy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
public class SearchBrandServiceImpl implements ISearchBrandService {

    private static final String FIELD_PREFIX_DATA = "data.";

    private static final String FIELD_PREFIX_SCM = "scm.";

    private static final int SOURCE_PAGE_SIZE = 500;

    private static final int PUBLISH_LOG_INTERVAL = 1000;

    /**
     * 排序字段 → 索引字段
     */
    private static final Map<String, String> SORT_FIELD_MAPPING = Map.of(
            BrandSearchPageInputDto.SORT_NAME_PINYIN_INITIAL, "data.namePinyinInitial"
    );

    @Autowired
    private SearchTemplate searchTemplate;

    @Autowired
    private ReconcileTemplate reconcileTemplate;

    @Autowired
    private IndexSyncTemplate indexSyncTemplate;

    @Autowired
    private SearchAfterCodec searchAfterCodec;

    @Autowired
    private BrandIndexManager indexManager;

    @Autowired
    private IDataBrandClient dataBrandClient;

    @Autowired
    private DataBrandIndexEventPublisher indexEventPublisher;

    @Autowired
    private SearchProperties properties;

    @Autowired
    private RedisDataBrandCategoryCache dataBrandCategoryCache;

    @Autowired
    private RedisScmBackCategoryCache scmBackCategoryCache;

    @Override
    public void syncDocument(BrandSearchDocOutputDto document) {
        if (null == document || StrUtil.isBlank(document.getBrandId())) {
            return;
        }
        indexManager.ensureIndex();
        try {
            indexSyncTemplate.upsert(IndexCoordinates.of(indexManager.currentWriteIndex()),
                    document.getBrandId(), document, RefreshPolicy.NONE);
        } catch (SearchException e) {
            throw new IllegalStateException("写入品牌索引文档失败，brandId=" + document.getBrandId(), e);
        }
    }

    @Override
    public void delete(String brandId) {
        if (StrUtil.isBlank(brandId)) {
            return;
        }
        indexManager.ensureIndex();
        try {
            indexSyncTemplate.delete(IndexCoordinates.of(indexManager.currentWriteIndex()),
                    brandId, RefreshPolicy.NONE);
        } catch (SearchException e) {
            throw new IllegalStateException("删除品牌索引文档失败，brandId=" + brandId, e);
        }
    }

    /**
     * 索引对账
     */
    @Override
    public void reconcile() {
        indexManager.ensureIndex();
        String index = indexManager.currentWriteIndex();

        Set<String> sourceIdSet = listSourceBrandIdSet();
        Set<String> indexIdSet = scanIndexIds(index);
        if (sourceIdSet.isEmpty() && !indexIdSet.isEmpty()) {
            throw new SearchBusinessException("search.brand.reconcile.sourceEmpty",
                    "品牌源数据为空，已中断对账以免误删索引文档");
        }

        Set<String> orphanIdSet = new HashSet<>(indexIdSet);
        orphanIdSet.removeAll(sourceIdSet);
        long orphanDeleted = deleteOrphanDocuments(index, orphanIdSet);
        long published = publishIndexEvents(sourceIdSet);

        log.info("品牌索引对账完成，index={} indexDoc={} sourceBrand={} orphanDeleted={} published={}",
                index, indexIdSet.size(), sourceIdSet.size(), orphanDeleted, published);
    }

    @Override
    public PageResponse<String> pageIds(BrandSearchPageInputDto inputDto) {
        SearchResult result = execute(inputDto);
        return toPageResponse(inputDto, result, result.ids());
    }

    private <T> PageResponse<T> toPageResponse(BrandSearchPageInputDto inputDto,
                                               SearchResult result,
                                               List<T> records) {
        PageResponse<T> response = new PageResponse<>(current(inputDto), pageSize(inputDto),
                result.total(), records);
        response.setSearchAfterToken(result.token());
        return response;
    }

    private SearchResult execute(BrandSearchPageInputDto inputDto) {
        indexManager.ensureIndex();

        long current = current(inputDto);
        long size = pageSize(inputDto);
        long from = Math.max(0L, (current - 1) * size);
        SearchAfterCodec.Token token = searchAfterCodec.decode(inputDto.getSearchAfterToken());
        boolean deepPaging = token != null && token.hasAfter();

        // offset 分页受 index.max_result_window 限制，超出后必须走 search_after 游标
        if (!deepPaging && from + size > properties.getMaxResultWindow()) {
            throw new SearchBusinessException("search.brand.page.exceedMaxWindow",
                    "超过最大翻页深度(" + properties.getMaxResultWindow()
                            + ")，请携带返回的 searchAfterToken 顺序翻页");
        }

        String pitId = deepPaging ? token.getPit() : null;
        if (deepPaging && StrUtil.isBlank(pitId)) {
            pitId = openPit();
        }

        SearchQuery query = SearchQuery.builder()
                .query(buildQuery(inputDto))
                .sorts(buildSort(inputDto.getSortField(), inputDto.getSortOrder()))
                .size((int) size)
                .from(deepPaging ? null : from)
                .searchAfter(deepPaging ? token.getAfter() : null)
                .pitId(pitId)
                .trackTotalHits(true)
                .fetchSource(false)
                .build();

        SearchPageResult<Map> result;
        try {
            result = searchTemplate.searchIds(query, IndexCoordinates.of(indexManager.readAlias()));
        } catch (SearchException e) {
            throw new SearchBusinessException("search.brand.query.failed", "品牌搜索失败");
        }

        return new SearchResult(result.ids(), result.total(), result.searchAfterToken());
    }

    private Set<String> scanIndexIds(String index) {
        try {
            return reconcileTemplate.scanIds(IndexCoordinates.of(index),
                    BrandIndexDefinition.SORT_FIELD_BRAND_ID, BrandIndexDefinition.SCAN_SIZE);
        } catch (SearchException e) {
            throw new SearchBusinessException("search.brand.reconcile.scanFailed",
                    "扫描索引文档失败", e);
        }
    }

    private long deleteOrphanDocuments(String index,
                                       Set<String> orphanIdSet) {
        try {
            return reconcileTemplate.deleteOrphans(IndexCoordinates.of(index), orphanIdSet,
                    BrandIndexDefinition.DELETE_BATCH_SIZE);
        } catch (SearchException e) {
            throw new SearchBusinessException("search.brand.bulkDelete.failed",
                    "批量删除索引文档失败", e);
        }
    }

    private String openPit() {
        try {
            return searchTemplate.openPit(IndexCoordinates.of(indexManager.readAlias()),
                    BrandIndexDefinition.PIT_KEEP_ALIVE_DURATION);
        } catch (SearchException e) {
            log.warn("打开 PIT 失败，退化为普通深分页", e);
            return null;
        }
    }

    private long current(BrandSearchPageInputDto inputDto) {
        return inputDto.getCurrent() == null || inputDto.getCurrent() < 1 ? 1L : inputDto.getCurrent();
    }

    private long pageSize(BrandSearchPageInputDto inputDto) {
        if (inputDto.getSize() == null || inputDto.getSize() < 1) {
            return 20L;
        }
        int max = Math.min(properties.getMaxPageSize(), BrandIndexDefinition.MAX_PAGE_SIZE);
        return Math.min(inputDto.getSize(), max);
    }

    /**
     * 品牌检索 DSL 构建。
     */
    private Map<String, Object> buildQuery(BrandSearchPageInputDto inputDto) {
        List<Object> filters = new ArrayList<>();

        applyDataCondition(filters, inputDto.getData());
        applyScmCondition(filters, inputDto.getScm());
        applyConfigState(filters, inputDto.getDomain(), inputDto.getConfigState());

        Map<String, Object> bool = new LinkedHashMap<>();
        if (CollectionUtil.isNotEmpty(filters)) {
            bool.put("filter", filters);
        }

        if (bool.isEmpty()) {
            return Map.of("match_all", Map.of());
        }
        return Map.of("bool", bool);
    }

    /**
     * 排序：业务排序字段 + brandId 兜底，保证深分页全序稳定
     */
    private List<Object> buildSort(String sortField,
                                   String sortOrder) {
        String field = SORT_FIELD_MAPPING.getOrDefault(sortField,
                SORT_FIELD_MAPPING.get(BrandSearchPageInputDto.SORT_NAME_PINYIN_INITIAL));
        String order = "DESC".equalsIgnoreCase(sortOrder) ? "desc" : "asc";

        // 项目规范：手工排序值越大越靠前，再按拼音首字母、品牌ID保证全序稳定
        return List.of(
                Map.of("data.sort", Map.of("order", "desc", "missing", "_last")),
                Map.of(field, Map.of("order", order)),
                Map.of("brandId", Map.of("order", "asc"))
        );
    }

    private void applyDataCondition(List<Object> filters,
                                    BrandDataCondition condition) {
        if (condition == null) {
            return;
        }
        addWildcard(filters, FIELD_PREFIX_DATA + "code.keyword", condition.getCode());
        addWildcard(filters, FIELD_PREFIX_DATA + "name.keyword", condition.getName());
        addWildcard(filters, FIELD_PREFIX_DATA + "nameEn.keyword", condition.getNameEn());
        addWildcard(filters, FIELD_PREFIX_DATA + "namePinyinFull", condition.getNamePinyinFull());
        addWildcard(filters, FIELD_PREFIX_DATA + "namePinyinInitial", condition.getNamePinyinInitial());

        addTerm(filters, FIELD_PREFIX_DATA + "status", condition.getStatus());

        applyCategoryCondition(filters, condition);

        addTerms(filters, FIELD_PREFIX_DATA + "createBy", condition.getCreateUserIdSet());
        addTerms(filters, FIELD_PREFIX_DATA + "updateBy", condition.getUpdateUserIdSet());

        addRange(filters, FIELD_PREFIX_DATA + "createTime",
                condition.getCreateStartTime(), condition.getCreateEndTime());
    }

    /**
     * 分类条件：品牌可关联分类树的任意层级，两个方向都应命中
     * <ul>
     *     <li>选中某项时，关联其子孙分类的品牌也能查到（路径字段写入期已展开，含子级）</li>
     *     <li>关联了父节点时，选中子节点也能查到品牌（用精确关联字段匹配选中项的祖先链路）</li>
     *     <li>选分类 + 包含未分配 → 上述命中 OR 未分配</li>
     * </ul>
     */
    private void applyCategoryCondition(List<Object> filters,
                                        BrandDataCondition condition) {
        boolean hasCategory = CollectionUtil.isNotEmpty(condition.getCategoryIdSet());
        boolean includeUnassigned = Boolean.TRUE.equals(condition.getUnassignedCategory());
        if (!hasCategory && !includeUnassigned) {
            return;
        }

        List<Object> shoulds = new ArrayList<>(2);
        if (hasCategory) {
            shoulds.add(SearchConditions.terms(FIELD_PREFIX_DATA + "categoryPathIds",
                    condition.getCategoryIdSet()));

            Set<String> parentIdSet = dataBrandCategoryCache.recursionListParentId(condition.getCategoryIdSet());
            if (CollectionUtil.isNotEmpty(parentIdSet)) {
                shoulds.add(SearchConditions.terms(FIELD_PREFIX_DATA + "categoryIds", parentIdSet));
            }
        }
        if (includeUnassigned) {
            shoulds.add(SearchConditions.term(FIELD_PREFIX_DATA + "unassignedCategory", true));
        }

        if (shoulds.size() == 1) {
            filters.add(shoulds.getFirst());
            return;
        }
        filters.add(SearchConditions.boolShould(shoulds, 1));
    }

    private void applyScmCondition(List<Object> filters,
                                   ScmBrandCondition condition) {
        if (condition == null) {
            return;
        }
        addTerm(filters, condition.getConfigId());
        addTerm(filters, FIELD_PREFIX_SCM + "status", condition.getStatus());
        applyBackCategoryCondition(filters, condition.getBackCategoryIdSet());

        addRange(filters, FIELD_PREFIX_SCM + "createTime",
                condition.getCreateStartTime(), condition.getCreateEndTime());
        addRange(filters, FIELD_PREFIX_SCM + "updateTime",
                condition.getUpdateStartTime(), condition.getUpdateEndTime());
    }

    /**
     * 后台分类条件：与品牌分类口径一致，选父级命中子孙关联，关联父级时选子级也能命中
     */
    private void applyBackCategoryCondition(List<Object> filters,
                                            Set<String> backCategoryIdSet) {
        if (CollectionUtil.isEmpty(backCategoryIdSet)) {
            return;
        }

        List<Object> shoulds = new ArrayList<>(2);
        shoulds.add(SearchConditions.terms(FIELD_PREFIX_SCM + "backCategoryPathIds", backCategoryIdSet));

        Set<String> parentIdSet = scmBackCategoryCache.recursionParentIdSet(backCategoryIdSet);
        if (CollectionUtil.isNotEmpty(parentIdSet)) {
            shoulds.add(SearchConditions.terms(FIELD_PREFIX_SCM + "backCategoryIds", parentIdSet));
        }

        if (shoulds.size() == 1) {
            filters.add(shoulds.getFirst());
            return;
        }
        filters.add(SearchConditions.boolShould(shoulds, 1));
    }

    /**
     * 业务域配置状态
     */
    private void applyConfigState(List<Object> filters,
                                  BrandIndexDomainEnum domain,
                                  DataBrandConfigStateEnum configState) {
        if (null == domain || BrandIndexDomainEnum.DATA == domain
                || null == configState || DataBrandConfigStateEnum.ANY == configState) {
            return;
        }
        Map<String, Object> exists = SearchConditions.exists(
                domain.name().toLowerCase(Locale.ROOT) + ".configId");
        if (DataBrandConfigStateEnum.CONFIGURED == configState) {
            filters.add(exists);
            return;
        }
        filters.add(SearchConditions.boolMustNot(exists));
    }

    private void addWildcard(List<Object> filters,
                             String field,
                             String value) {
        if (StrUtil.isBlank(value)) {
            return;
        }
        filters.add(SearchConditions.wildcard(field, "*" + value.trim() + "*", true));
    }

    private void addTerm(List<Object> filters,
                         String field,
                         StatusEnum status) {
        if (status == null) {
            return;
        }
        filters.add(SearchConditions.term(field, status.getCode()));
    }

    private void addTerm(List<Object> filters,
                         String value) {
        if (StrUtil.isBlank(value)) {
            return;
        }
        filters.add(SearchConditions.term("scm.configId", value));
    }

    private void addTerms(List<Object> filters,
                          String field,
                          Set<String> values) {
        if (CollectionUtil.isEmpty(values)) {
            return;
        }
        filters.add(SearchConditions.terms(field, values));
    }

    private void addRange(List<Object> filters,
                          String field,
                          Long start,
                          Long end) {
        if (start == null && end == null) {
            return;
        }
        filters.add(SearchConditions.range(field, start, end));
    }

    /**
     * 源数据全部品牌ID（keyset 游标翻页）
     */
    private Set<String> listSourceBrandIdSet() {
        Set<String> brandIdSet = new LinkedHashSet<>();
        String cursorId = null;

        while (true) {
            DataBrandIndexDocQueryInputDto query = new DataBrandIndexDocQueryInputDto();
            query.setCursorId(cursorId);
            query.setSize(SOURCE_PAGE_SIZE);

            DataBrandIndexDocPageOutputDto page = dataBrandClient.listIndexDocPage(query);
            if (page == null || CollectionUtil.isEmpty(page.getRecords())) {
                break;
            }
            for (DataBrandIndexDocOutputDto record : page.getRecords()) {
                if (StrUtil.isNotBlank(record.getBrandId())) {
                    brandIdSet.add(record.getBrandId());
                }
            }

            if (!Boolean.TRUE.equals(page.getHasMore()) || StrUtil.isBlank(page.getNextCursorId())) {
                break;
            }
            cursorId = page.getNextCursorId();
        }
        return brandIdSet;
    }

    /**
     * 逐个品牌投递索引事件，由消费端复用统一装配逻辑覆盖写入
     */
    private long publishIndexEvents(Set<String> sourceIdSet) {
        long published = 0L;
        for (String brandId : sourceIdSet) {
            indexEventPublisher.publish(brandId);
            published++;
            if (published % PUBLISH_LOG_INTERVAL == 0) {
                log.info("品牌索引对账-已投递同步事件 {} 条", published);
            }
        }
        return published;
    }

    private record SearchResult(List<String> ids,
                                long total,
                                String token) {
    }

}
