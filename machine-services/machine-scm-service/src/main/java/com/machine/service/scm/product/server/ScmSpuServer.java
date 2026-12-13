package com.machine.service.scm.product.server;

import cn.hutool.json.JSONUtil;
import com.machine.client.scm.product.IScmSpuClient;
import com.machine.client.scm.product.dto.input.ScmSpuAuditInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuChangeIdentityInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuCreateInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuQueryPageInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuUpdateInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuUpdateStatusInputDto;
import com.machine.client.scm.product.dto.output.ScmSpuDetailOutputDto;
import com.machine.client.scm.product.dto.output.ScmSpuListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.scm.product.service.IScmSpuService;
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
@RequestMapping("server/scm/product/spu")
public class ScmSpuServer implements IScmSpuClient {

    @Autowired
    private IScmSpuService spuService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated ScmSpuCreateInputDto inputDto) {
        log.info("创建SPU，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return spuService.create(inputDto);
    }

    @Override
    @PostMapping("delete")
    public void deleteById(@RequestBody @Validated IdRequest request) {
        log.info("删除SPU，request={}", JSONUtil.toJsonStr(request));
        spuService.deleteById(request);
    }

    @Override
    @PostMapping("update")
    public void update(@RequestBody @Validated ScmSpuUpdateInputDto inputDto) {
        log.info("修改SPU，inputDto={}", JSONUtil.toJsonStr(inputDto));
        spuService.update(inputDto);
    }

    @Override
    @PostMapping("update_status")
    public void updateStatus(@RequestBody @Validated ScmSpuUpdateStatusInputDto inputDto) {
        log.info("修改SPU状态，inputDto={}", JSONUtil.toJsonStr(inputDto));
        spuService.updateStatus(inputDto);
    }

    @Override
    @PostMapping("change_identity")
    public void changeIdentity(@RequestBody @Validated ScmSpuChangeIdentityInputDto inputDto) {
        log.info("变更SPU身份信息，inputDto={}", JSONUtil.toJsonStr(inputDto));
        spuService.changeIdentity(inputDto);
    }

    @Override
    @PostMapping("submit_audit")
    public void submitAudit(@RequestBody @Validated IdRequest request) {
        log.info("提交SPU审核，request={}", JSONUtil.toJsonStr(request));
        spuService.submitAudit(request);
    }

    @Override
    @PostMapping("withdraw_audit")
    public void withdrawAudit(@RequestBody @Validated IdRequest request) {
        log.info("撤回SPU审核，request={}", JSONUtil.toJsonStr(request));
        spuService.withdrawAudit(request);
    }

    @Override
    @PostMapping("audit")
    public void audit(@RequestBody @Validated ScmSpuAuditInputDto inputDto) {
        log.info("SPU审核回调，inputDto={}", JSONUtil.toJsonStr(inputDto));
        spuService.audit(inputDto);
    }

    @Override
    @PostMapping("detail")
    public ScmSpuDetailOutputDto getById(@RequestBody @Validated IdRequest request) {
        return spuService.getById(request);
    }

    @Override
    @PostMapping("list_by_id_set")
    public List<ScmSpuListOutputDto> listByIdSet(@RequestBody @Validated IdSetRequest request) {
        return spuService.listByIdSet(request);
    }

    @Override
    @PostMapping("select_page")
    public PageResponse<ScmSpuListOutputDto> selectPage(@RequestBody @Validated ScmSpuQueryPageInputDto inputDto) {
        return spuService.selectPage(inputDto);
    }
}
