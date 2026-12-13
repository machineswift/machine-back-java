package com.machine.service.scm.product.server;

import cn.hutool.json.JSONUtil;
import com.machine.client.scm.product.IScmSkuClient;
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
import com.machine.service.scm.product.service.IScmSkuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("server/scm/product/sku")
public class ScmSkuServer implements IScmSkuClient {

    @Autowired
    private IScmSkuService skuService;

    @Override
    @PostMapping("list_by_product_id")
    public List<ScmSkuOutputDto> listByProductId(@RequestBody @Validated IdRequest request) {
        return skuService.listByProductId(request);
    }

    @Override
    @PostMapping("detail")
    public ScmSkuOutputDto getById(@RequestBody @Validated IdRequest request) {
        return skuService.getById(request);
    }

    @Override
    @PostMapping("batch_create")
    public void batchCreate(@RequestBody @Validated ScmSkuBatchCreateInputDto inputDto) {
        log.info("批量新增商品SKU，inputDto={}", JSONUtil.toJsonStr(inputDto));
        skuService.batchCreate(inputDto);
    }

    @Override
    @PostMapping("batch_update")
    public void batchUpdate(@RequestBody @Validated ScmSkuBatchUpdateInputDto inputDto) {
        log.info("批量修改商品SKU，inputDto={}", JSONUtil.toJsonStr(inputDto));
        skuService.batchUpdate(inputDto);
    }

    @Override
    @PostMapping("update_media")
    public void updateMedia(@RequestBody @Validated ScmSkuUpdateMediaInputDto inputDto) {
        log.info("修改SKU附件，inputDto={}", JSONUtil.toJsonStr(inputDto));
        skuService.updateMedia(inputDto);
    }

    @Override
    @PostMapping("update_status")
    public void updateStatus(@RequestBody @Validated ScmSkuUpdateStatusInputDto inputDto) {
        log.info("启用/禁用SKU，inputDto={}", JSONUtil.toJsonStr(inputDto));
        skuService.updateStatus(inputDto);
    }

    @Override
    @PostMapping("batch_delete")
    public void batchDelete(@RequestBody @Validated ScmSkuBatchDeleteInputDto inputDto) {
        log.info("批量删除SKU，inputDto={}", JSONUtil.toJsonStr(inputDto));
        skuService.batchDelete(inputDto);
    }

    @Override
    @PostMapping("select_page")
    public PageResponse<ScmSkuListOutputDto> selectPage(@RequestBody @Validated ScmSkuQueryPageInputDto inputDto) {
        return skuService.selectPage(inputDto);
    }
}
