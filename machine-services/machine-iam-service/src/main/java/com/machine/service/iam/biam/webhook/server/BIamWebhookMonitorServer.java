package com.machine.service.iam.biam.webhook.server;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.IBIamWebhookMonitorClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookMonitorEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookMonitorEndpointOutputDto;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookMonitorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("server/iam/biam/webhook/monitor")
public class BIamWebhookMonitorServer implements IBIamWebhookMonitorClient {

    @Autowired
    private IBIamWebhookMonitorService webhookMonitorService;

    @Override
    @PostMapping("select_endpoint_page")
    public PageResponse<BIamWebhookMonitorEndpointOutputDto> selectEndpointPage(
            @RequestBody @Validated BIamWebhookMonitorEndpointPageQueryInputDto inputDto) {
        Page<BIamWebhookMonitorEndpointOutputDto> pageResult = webhookMonitorService.selectEndpointPage(inputDto);
        return new PageResponse<>(
                pageResult.getCurrent(),
                pageResult.getSize(),
                pageResult.getTotal(),
                pageResult.getRecords());
    }

}
