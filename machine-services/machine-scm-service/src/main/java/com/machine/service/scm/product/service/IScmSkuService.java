package com.machine.service.scm.product.service;

import com.machine.client.scm.product.dto.input.ScmSkuBatchCreateInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuBatchDeleteInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuBatchUpdateInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuQueryPageInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuUpdateMediaInputDto;
import com.machine.client.scm.product.dto.input.ScmSkuUpdateStatusInputDto;
import com.machine.client.scm.product.dto.output.ScmSkuListOutputDto;
import com.machine.client.scm.product.dto.output.ScmSkuOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

import java.util.List;

public interface IScmSkuService {

    List<ScmSkuOutputDto> listByProductId(IdRequest request);

    ScmSkuOutputDto getById(IdRequest request);

    /**
     * 批量新增SKU：商品审核中不可维护，编码与规格组合在商品内唯一
     */
    void batchCreate(ScmSkuBatchCreateInputDto inputDto);

    /**
     * 批量修改SKU：只更新传入的 SKU，商品审核中不可维护
     */
    void batchUpdate(ScmSkuBatchUpdateInputDto inputDto);

    /**
     * 修改单个SKU附件：不传分组不改动，空集合清空，非空集合以传入的完整文件ID为准
     */
    void updateMedia(ScmSkuUpdateMediaInputDto inputDto);

    void updateStatus(ScmSkuUpdateStatusInputDto inputDto);

    /**
     * 批量删除SKU：商品在售或审核中不可删除
     */
    void batchDelete(ScmSkuBatchDeleteInputDto inputDto);

    PageResponse<ScmSkuListOutputDto> selectPage(ScmSkuQueryPageInputDto inputDto);
}
