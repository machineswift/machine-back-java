package com.machine.service.iam.biam.webhook.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookMonitorEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookMonitorEndpointOutputDto;

public interface IBIamWebhookMonitorService {

    Page<BIamWebhookMonitorEndpointOutputDto> selectEndpointPage(BIamWebhookMonitorEndpointPageQueryInputDto inputDto);

}
