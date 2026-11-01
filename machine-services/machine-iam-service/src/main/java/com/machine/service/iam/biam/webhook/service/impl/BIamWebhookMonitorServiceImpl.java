package com.machine.service.iam.biam.webhook.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookMonitorEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookMonitorEndpointOutputDto;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEndpointDao;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookMonitorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Webhook 运行监控
 */
@Slf4j
@Service
public class BIamWebhookMonitorServiceImpl implements IBIamWebhookMonitorService {

    @Autowired
    private IBIamWebhookEndpointDao webhookEndpointDao;

    @Override
    public Page<BIamWebhookMonitorEndpointOutputDto> selectEndpointPage(
            BIamWebhookMonitorEndpointPageQueryInputDto inputDto) {
        return webhookEndpointDao.selectMonitorPage(inputDto);
    }

}
