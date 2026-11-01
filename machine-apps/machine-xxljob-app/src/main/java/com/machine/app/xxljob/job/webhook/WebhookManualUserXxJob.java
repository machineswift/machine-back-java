package com.machine.app.xxljob.job.webhook;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.input.BIamUserQueryListOffsetInputDto;
import com.machine.client.iam.biam.user.dto.output.BIamUserListOutputDto;
import com.machine.sdk.base.context.AppContextHolder;
import com.machine.sdk.base.model.dto.IdDto;
import com.machine.sdk.self.envm.EventTypeEnum;
import com.machine.starter.mq.producer.BiamWebhookEventPublisher;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.machine.sdk.base.constant.ContextConstant.SYSTEM_USER_ID;

@Slf4j
@Component
public class WebhookManualUserXxJob {

    @Autowired
    private IBIamUserClient userClient;

    @Autowired
    private BiamWebhookEventPublisher webhookEventPublisher;

    @XxlJob("WebhookUserJobHandler")
    public void webhookUserJobHandler() {
        AppContextHolder.getContext().setUserId(SYSTEM_USER_ID);
        String param = XxlJobHelper.getJobParam();
        XxlJobHelper.log("XXL-JOB, Webhook抛出用户创建事件开始");

        String offset = null;

        while (true) {
            BIamUserQueryListOffsetInputDto inputDto = new BIamUserQueryListOffsetInputDto();
            inputDto.setOffset(offset);
            inputDto.setSize(100);
            List<BIamUserListOutputDto> outputDtoList = userClient.listByOffset(inputDto);
            if (CollectionUtil.isEmpty(outputDtoList)) {
                break;
            }

            for (BIamUserListOutputDto outputDto : outputDtoList) {
                //判断是否是全部
                if (StrUtil.isBlank(param)) {
                    return;
                } else if ("ALL".equals(param)) {
                    webhookEventPublisher.sendWebhookEvent(EventTypeEnum.BIAM_USER_CREATE, new IdDto(outputDto.getId()));
                } else {
                    webhookEventPublisher.sendWebhookEvent(param, EventTypeEnum.BIAM_USER_CREATE, new IdDto(outputDto.getId()));
                }
            }

            offset = outputDtoList.getLast().getId();
        }
        XxlJobHelper.log("XXL-JOB, Webhook抛出用户创建事件结束");
        AppContextHolder.getContext().clear();
    }
}