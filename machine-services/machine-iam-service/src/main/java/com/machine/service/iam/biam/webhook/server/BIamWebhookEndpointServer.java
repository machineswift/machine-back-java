package com.machine.service.iam.biam.webhook.server;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.IBIamWebhookEndpointClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdatePauseInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdateStatusInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdateSubscriptionInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointCacheOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointSimpleOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointStatusCountOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointSubscriptionOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookEndpointService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("server/iam/biam/webhook/endpoint")
public class BIamWebhookEndpointServer implements IBIamWebhookEndpointClient {

    @Autowired
    private IBIamWebhookEndpointService webhookEndpointService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated BIamWebhookEndpointCreateInputDto inputDto) {
        log.info("创建Webhook接收端，inputDto={}", inputDto);
        return webhookEndpointService.create(inputDto);
    }

    @Override
    @PostMapping("delete")
    public int delete(@RequestBody @Validated IdRequest request) {
        log.info("删除Webhook接收端，request={}", JSONUtil.toJsonStr(request));
        return webhookEndpointService.delete(request);
    }

    @Override
    @PostMapping("update")
    public int update(@RequestBody @Validated BIamWebhookEndpointUpdateInputDto inputDto) {
        log.info("修改Webhook接收端，inputDto={}", inputDto);
        return webhookEndpointService.update(inputDto);
    }

    @Override
    @PostMapping("update_status")
    public int updateStatus(@RequestBody @Validated BIamWebhookEndpointUpdateStatusInputDto inputDto) {
        log.info("修改Webhook接收端状态，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookEndpointService.updateStatus(inputDto);
    }

    @Override
    @PostMapping("update_pause")
    public int updatePause(@RequestBody @Validated BIamWebhookEndpointUpdatePauseInputDto inputDto) {
        log.info("暂停/恢复Webhook接收端投递，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookEndpointService.updatePause(inputDto);
    }

    @Override
    @PostMapping("update_subscription")
    public void updateSubscription(@RequestBody @Validated BIamWebhookEndpointUpdateSubscriptionInputDto inputDto) {
        log.info("修改Webhook接收端订阅关系，inputDto={}", JSONUtil.toJsonStr(inputDto));
        webhookEndpointService.updateSubscription(inputDto);
    }

    @Override
    @PostMapping("detail")
    public BIamWebhookEndpointDetailOutputDto detail(@RequestBody @Validated IdRequest request) {
        return webhookEndpointService.detail(request);
    }

    @Override
    @PostMapping("detail_cache")
    public BIamWebhookEndpointCacheOutputDto detailCache(@RequestBody @Validated IdRequest request) {
        return webhookEndpointService.detailCache(request);
    }

    @Override
    @PostMapping("detail_subscription")
    public BIamWebhookEndpointSubscriptionOutputDto detailSubscription(@RequestBody @Validated IdRequest request) {
        return webhookEndpointService.detailSubscription(request);
    }

    @Override
    @PostMapping("map_by_idSet")
    public Map<String, BIamWebhookEndpointSimpleOutputDto> mapByIdSet(@RequestBody @Validated IdSetRequest request) {
        return webhookEndpointService.mapByIdSet(request);
    }

    @Override
    @GetMapping("status_count")
    public BIamWebhookEndpointStatusCountOutputDto statusCount() {
        return webhookEndpointService.statusCount();
    }

    @Override
    @PostMapping("list_delivery_endpoint_id")
    public List<String> listDeliveryEndpointId() {
        return webhookEndpointService.listDeliveryEndpointId();
    }

    @Override
    @PostMapping("select_page")
    public PageResponse<BIamWebhookEndpointListOutputDto> selectPage(@RequestBody @Validated BIamWebhookEndpointPageQueryInputDto inputDto) {
        Page<BIamWebhookEndpointListOutputDto> pageResult = webhookEndpointService.selectPage(inputDto);
        return new PageResponse<>(
                pageResult.getCurrent(),
                pageResult.getSize(),
                pageResult.getTotal(),
                pageResult.getRecords());
    }
}
