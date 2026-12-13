package com.machine.service.scm.product.server;

import cn.hutool.json.JSONUtil;
import com.machine.client.scm.product.IScmProductClient;
import com.machine.client.scm.product.dto.input.ScmProductAuditInputDto;
import com.machine.client.scm.product.dto.input.ScmProductCreateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductQueryPageInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateFreightTemplateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateSaleStatusInputDto;
import com.machine.client.scm.product.dto.output.ScmProductDetailOutputDto;
import com.machine.client.scm.product.dto.output.ScmProductListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.scm.product.service.IScmProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("server/scm/product/product")
public class ScmProductServer implements IScmProductClient {

    @Autowired
    private IScmProductService productService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated ScmProductCreateInputDto inputDto) {
        log.info("创建商品，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return productService.create(inputDto);
    }

    @Override
    @PostMapping("delete")
    public void deleteById(@RequestBody @Validated IdRequest request) {
        log.info("删除商品，request={}", JSONUtil.toJsonStr(request));
        productService.deleteById(request);
    }

    @Override
    @PostMapping("update")
    public void update(@RequestBody @Validated ScmProductUpdateInputDto inputDto) {
        log.info("修改商品，inputDto={}", JSONUtil.toJsonStr(inputDto));
        productService.update(inputDto);
    }

    @Override
    @PostMapping("update_freight_template")
    public void updateFreightTemplate(@RequestBody @Validated ScmProductUpdateFreightTemplateInputDto inputDto) {
        log.info("设置/取消商品运费模板，inputDto={}", JSONUtil.toJsonStr(inputDto));
        productService.updateFreightTemplate(inputDto);
    }

    @Override
    @PostMapping("submit_audit")
    public void submitAudit(@RequestBody @Validated IdRequest request) {
        log.info("提交商品审核，request={}", JSONUtil.toJsonStr(request));
        productService.submitAudit(request);
    }

    @Override
    @PostMapping("withdraw_audit")
    public void withdrawAudit(@RequestBody @Validated IdRequest request) {
        log.info("撤回商品审核，request={}", JSONUtil.toJsonStr(request));
        productService.withdrawAudit(request);
    }

    @Override
    @PostMapping("audit")
    public void audit(@RequestBody @Validated ScmProductAuditInputDto inputDto) {
        log.info("商品审核回调，inputDto={}", JSONUtil.toJsonStr(inputDto));
        productService.audit(inputDto);
    }

    @Override
    @PostMapping("update_sale_status")
    public void updateSaleStatus(@RequestBody @Validated ScmProductUpdateSaleStatusInputDto inputDto) {
        log.info("更新商品销售状态，inputDto={}", JSONUtil.toJsonStr(inputDto));
        productService.updateSaleStatus(inputDto);
    }

    @Override
    @PostMapping("detail")
    public ScmProductDetailOutputDto getById(@RequestBody @Validated IdRequest request) {
        return productService.getById(request);
    }

    @Override
    @PostMapping("select_page")
    public PageResponse<ScmProductListOutputDto> selectPage(@RequestBody @Validated ScmProductQueryPageInputDto inputDto) {
        return productService.selectPage(inputDto);
    }
}
