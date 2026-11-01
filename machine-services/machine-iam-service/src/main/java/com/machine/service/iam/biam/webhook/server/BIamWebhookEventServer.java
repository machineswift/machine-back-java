package com.machine.service.iam.biam.webhook.server;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.IBIamWebhookEventClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventUpdateStatusInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventSimpleOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookEventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("server/iam/biam/webhook/event")
public class BIamWebhookEventServer implements IBIamWebhookEventClient {

    @Autowired
    private IBIamWebhookEventService webhookEventService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated BIamWebhookEventCreateInputDto inputDto) {
        log.info("创建Webhook事件，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookEventService.create(inputDto);
    }

    @Override
    @PostMapping("delete")
    public int delete(@RequestBody @Validated IdRequest request) {
        log.info("删除Webhook事件，request={}", JSONUtil.toJsonStr(request));
        return webhookEventService.delete(request);
    }

    @Override
    @PostMapping("update")
    public int update(@RequestBody @Validated BIamWebhookEventUpdateInputDto inputDto) {
        log.info("修改Webhook事件，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookEventService.update(inputDto);
    }

    @Override
    @PostMapping("update_status")
    public int updateStatus(@RequestBody @Validated BIamWebhookEventUpdateStatusInputDto inputDto) {
        log.info("修改Webhook事件状态，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookEventService.updateStatus(inputDto);
    }

    @Override
    @PostMapping("detail")
    public BIamWebhookEventDetailOutputDto detail(@RequestBody @Validated IdRequest request) {
        return webhookEventService.detail(request);
    }

    @Override
    @PostMapping("map_by_idSet")
    public Map<String, BIamWebhookEventSimpleOutputDto> mapByIdSet(@RequestBody @Validated IdSetRequest request) {
        return webhookEventService.mapByIdSet(request);
    }

    @Override
    @PostMapping("select_page")
    public PageResponse<BIamWebhookEventListOutputDto> selectPage(@RequestBody @Validated BIamWebhookEventPageQueryInputDto inputDto) {
        Page<BIamWebhookEventListOutputDto> pageResult = webhookEventService.selectPage(inputDto);
        return new PageResponse<>(
                pageResult.getCurrent(),
                pageResult.getSize(),
                pageResult.getTotal(),
                pageResult.getRecords());
    }
}
