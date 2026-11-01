package com.machine.service.iam.biam.webhook.server;

import cn.hutool.json.JSONUtil;
import com.machine.client.iam.biam.webhook.IBIamWebhookEventCategoryClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryUpdateParentInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventCategoryDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventCategoryTreeSimpleOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.tool.Tuples;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookEventCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("server/iam/biam/webhook/event_category")
public class BIamWebhookEventCategoryServer implements IBIamWebhookEventCategoryClient {

    @Autowired
    private IBIamWebhookEventCategoryService webhookEventCategoryService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated BIamWebhookEventCategoryCreateInputDto inputDto) {
        log.info("创建Webhook事件分类，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookEventCategoryService.create(inputDto);
    }

    @Override
    @PostMapping("delete")
    public int delete(@RequestBody @Validated IdRequest request) {
        log.info("删除Webhook事件分类，request={}", JSONUtil.toJsonStr(request));
        return webhookEventCategoryService.delete(request);
    }

    @Override
    @PostMapping("update")
    public int update(@RequestBody @Validated BIamWebhookEventCategoryUpdateInputDto inputDto) {
        log.info("修改Webhook事件分类，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookEventCategoryService.update(inputDto);
    }

    @Override
    @PostMapping("updateParent")
    public int updateParent(@RequestBody @Validated BIamWebhookEventCategoryUpdateParentInputDto inputDto) {
        log.info("修改Webhook事件分类父节点，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookEventCategoryService.updateParent(inputDto);
    }

    @Override
    @PostMapping("detail")
    public BIamWebhookEventCategoryDetailOutputDto detail(@RequestBody @Validated IdRequest request) {
        return webhookEventCategoryService.detail(request);
    }

    @Override
    @GetMapping("tree_all_simple")
    public Tuples.Tuple2<String, BIamWebhookEventCategoryTreeSimpleOutputDto> treeAllSimple() {
        return webhookEventCategoryService.treeAllSimple();
    }
}
