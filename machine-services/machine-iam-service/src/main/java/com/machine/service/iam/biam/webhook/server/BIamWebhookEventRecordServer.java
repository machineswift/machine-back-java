package com.machine.service.iam.biam.webhook.server;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.IBIamWebhookEventRecordClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventRecordCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventRecordPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventRecordListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventRecordOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookEventRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("server/iam/biam/webhook/event_record")
public class BIamWebhookEventRecordServer implements IBIamWebhookEventRecordClient {

    @Autowired
    private IBIamWebhookEventRecordService webhookEventRecordService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated BIamWebhookEventRecordCreateInputDto inputDto) {
        log.info("记录Webhook事件，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookEventRecordService.create(inputDto);
    }

    @Override
    @PostMapping("detail")
    public BIamWebhookEventRecordOutputDto detail(@RequestBody @Validated IdRequest request) {
        return webhookEventRecordService.detail(request);
    }

    @Override
    @PostMapping("select_page")
    public PageResponse<BIamWebhookEventRecordListOutputDto> selectPage(@RequestBody @Validated BIamWebhookEventRecordPageQueryInputDto inputDto) {
        Page<BIamWebhookEventRecordListOutputDto> pageResult = webhookEventRecordService.selectPage(inputDto);
        return new PageResponse<>(
                pageResult.getCurrent(),
                pageResult.getSize(),
                pageResult.getTotal(),
                pageResult.getRecords());
    }

}
