package com.machine.service.scm.series.server;

import cn.hutool.json.JSONUtil;
import com.machine.client.scm.series.IScmSeriesClient;
import com.machine.client.scm.series.dto.input.ScmSeriesCreateInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesQueryListInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesUpdateInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesUpdateStatusInputDto;
import com.machine.client.scm.series.dto.output.ScmSeriesDetailOutputDto;
import com.machine.client.scm.series.dto.output.ScmSeriesListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.service.scm.series.service.IScmSeriesService;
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
@RequestMapping("server/scm/brand/series")
public class ScmSeriesServer implements IScmSeriesClient {

    @Autowired
    private IScmSeriesService seriesService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated ScmSeriesCreateInputDto inputDto) {
        log.info("创建商品系列，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return seriesService.create(inputDto);
    }

    @Override
    @PostMapping("delete")
    public void deleteById(@RequestBody @Validated IdRequest request) {
        log.info("删除商品系列，id={}", request.getId());
        seriesService.deleteById(request);
    }

    @Override
    @PostMapping("update")
    public void update(@RequestBody @Validated ScmSeriesUpdateInputDto inputDto) {
        log.info("修改商品系列，inputDto={}", JSONUtil.toJsonStr(inputDto));
        seriesService.update(inputDto);
    }

    @Override
    @PostMapping("update_status")
    public void updateStatus(@RequestBody @Validated ScmSeriesUpdateStatusInputDto inputDto) {
        log.info("修改商品系列状态，inputDto={}", JSONUtil.toJsonStr(inputDto));
        seriesService.updateStatus(inputDto);
    }

    @Override
    @PostMapping("detail")
    public ScmSeriesDetailOutputDto getById(@RequestBody @Validated IdRequest request) {
        return seriesService.getById(request);
    }

    @Override
    @PostMapping("list")
    public List<ScmSeriesListOutputDto> list(@RequestBody @Validated ScmSeriesQueryListInputDto inputDto) {
        return seriesService.list(inputDto);
    }

    @Override
    @PostMapping("list_by_id_set")
    public List<ScmSeriesListOutputDto> listByIdSet(@RequestBody @Validated IdSetRequest request) {
        return seriesService.listByIdSet(request);
    }
}
