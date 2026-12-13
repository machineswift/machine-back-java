package com.machine.service.scm.freight.server;

import cn.hutool.json.JSONUtil;
import com.machine.client.scm.freight.IScmFreightTemplateClient;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateCreateInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateQueryListInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateQueryPageInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateSetDefaultInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateUpdateInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateUpdateStatusInputDto;
import com.machine.client.scm.freight.dto.output.ScmFreightTemplateDetailOutputDto;
import com.machine.client.scm.freight.dto.output.ScmFreightTemplateListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.scm.freight.service.IScmFreightTemplateService;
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
@RequestMapping("server/scm/freight/template")
public class ScmFreightTemplateServer implements IScmFreightTemplateClient {

    @Autowired
    private IScmFreightTemplateService freightTemplateService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated ScmFreightTemplateCreateInputDto inputDto) {
        log.info("创建运费模板，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return freightTemplateService.create(inputDto);
    }

    @Override
    @PostMapping("delete")
    public void deleteById(@RequestBody @Validated IdRequest request) {
        log.info("删除运费模板，request={}", JSONUtil.toJsonStr(request));
        freightTemplateService.deleteById(request);
    }

    @Override
    @PostMapping("update")
    public void update(@RequestBody @Validated ScmFreightTemplateUpdateInputDto inputDto) {
        log.info("修改运费模板，inputDto={}", JSONUtil.toJsonStr(inputDto));
        freightTemplateService.update(inputDto);
    }

    @Override
    @PostMapping("update_status")
    public void updateStatus(@RequestBody @Validated ScmFreightTemplateUpdateStatusInputDto inputDto) {
        log.info("修改运费模板状态，inputDto={}", JSONUtil.toJsonStr(inputDto));
        freightTemplateService.updateStatus(inputDto);
    }

    @Override
    @PostMapping("set_default")
    public void setDefault(@RequestBody @Validated ScmFreightTemplateSetDefaultInputDto inputDto) {
        log.info("设置默认运费模板，inputDto={}", JSONUtil.toJsonStr(inputDto));
        freightTemplateService.setDefault(inputDto);
    }

    @Override
    @PostMapping("detail")
    public ScmFreightTemplateDetailOutputDto getById(@RequestBody @Validated IdRequest request) {
        return freightTemplateService.getById(request);
    }

    @Override
    @PostMapping("list_simple")
    public List<ScmFreightTemplateListOutputDto> listSimple(
            @RequestBody @Validated ScmFreightTemplateQueryListInputDto inputDto) {
        return freightTemplateService.listSimple(inputDto);
    }

    @Override
    @PostMapping("select_page")
    public PageResponse<ScmFreightTemplateListOutputDto> selectPage(
            @RequestBody @Validated ScmFreightTemplateQueryPageInputDto inputDto) {
        return freightTemplateService.selectPage(inputDto);
    }
}
