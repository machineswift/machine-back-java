package com.machine.client.scm.product;

import com.machine.client.scm.product.dto.input.ScmSkuBatchCreateInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuBatchDeleteInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuBatchUpdateInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuQueryPageInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuUpdateMediaInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuUpdateStatusInputDto;
import com.machine.client.scm.product.dto.output.ScmSkuListOutputDto;
import com.machine.client.scm.product.dto.output.ScmSkuOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "machine-scm-service",
        path = "machine-scm-service/server/scm/product/sku",
        configuration = OpenFeignMinTimeConfig.class)
public interface IScmSkuClient {

    @PostMapping("list_by_product_id")
    List<ScmSkuOutputDto> listByProductId(@RequestBody @Valid IdRequest request);

    @PostMapping("detail")
    ScmSkuOutputDto getById(@RequestBody @Valid IdRequest request);

    @PostMapping("batch_create")
    void batchCreate(@RequestBody @Valid ScmSkuBatchCreateInputDto inputDto);

    @PostMapping("batch_update")
    void batchUpdate(@RequestBody @Valid ScmSkuBatchUpdateInputDto inputDto);

    @PostMapping("update_media")
    void updateMedia(@RequestBody @Valid ScmSkuUpdateMediaInputDto inputDto);

    /**
     * 启用/禁用单个SKU：只改状态，不影响价格等经营字段。
     */
    @PostMapping("update_status")
    void updateStatus(@RequestBody @Valid ScmSkuUpdateStatusInputDto inputDto);

    /**
     * 批量删除SKU：仅商品未上架且非审核中时可删；已被库存/订单占用的SKU应禁用而非删除。
     */
    @PostMapping("batch_delete")
    void batchDelete(@RequestBody @Valid ScmSkuBatchDeleteInputDto inputDto);

    @PostMapping("select_page")
    PageResponse<ScmSkuListOutputDto> selectPage(@RequestBody @Valid ScmSkuQueryPageInputDto inputDto);
}
