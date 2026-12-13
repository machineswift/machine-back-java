package com.machine.client.search.brand.dto.input;

import com.machine.sdk.base.envm.data.brand.DataBrandConfigStateEnum;
import com.machine.sdk.base.envm.search.brand.BrandIndexDomainEnum;
import com.machine.sdk.base.model.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 品牌搜索分页入参。
 */
@Data
@Schema
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BrandSearchPageInputDto extends PageRequest {

    /**
     * 排序字段：namePinyinInitial
     */
    public static final String SORT_NAME_PINYIN_INITIAL = "namePinyinInitial";

    @Schema(description = "主数据域条件")
    private BrandDataCondition data;

    @Schema(description = "SCM 配置域条件")
    private ScmBrandCondition scm;

    @Schema(description = "预留：新增服务域条件")
    private Map<String, Object> ext;

    @Schema(description = "排序字段，默认 namePinyinInitial")
    private String sortField = SORT_NAME_PINYIN_INITIAL;

    @Schema(description = "排序方向：ASC / DESC，默认 ASC")
    private String sortOrder = "ASC";

    @Schema(description = "深分页游标，由上一页返回，原样回传")
    private String searchAfterToken;

    @Schema(description = "业务域：不传=不按配置域过滤；DATA 为主数据域，不可作为配置域")
    private BrandIndexDomainEnum domain;

    @Schema(description = "该业务域的配置状态")
    private DataBrandConfigStateEnum configState = DataBrandConfigStateEnum.ANY;

}
