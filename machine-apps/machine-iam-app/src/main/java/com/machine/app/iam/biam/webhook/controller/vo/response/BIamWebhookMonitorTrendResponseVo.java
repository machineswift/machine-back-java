package com.machine.app.iam.biam.webhook.controller.vo.response;

import com.machine.sdk.base.envm.biam.webhook.BIamWebhookMonitorIntervalEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookMonitorTrendResponseVo {

    @Schema(description = "实际使用的统计粒度")
    private BIamWebhookMonitorIntervalEnum interval;

    @Schema(description = "趋势数据点，按 bucketTime 升序")
    private List<Point> points;

    @Data
    @Schema
    @NoArgsConstructor
    public static class Point {

        @Schema(description = "统计时间桶开始时间（毫秒时间戳）")
        private Long bucketTime;

        @Schema(description = "创建任务数")
        private Long createdTaskCount;

        @Schema(description = "成功任务数")
        private Long successTaskCount;

        @Schema(description = "HTTP 请求尝试次数")
        private Long httpAttemptCount;

        @Schema(description = "HTTP 请求失败次数")
        private Long httpFailureCount;

        @Schema(description = "HTTP 请求超时次数")
        private Long httpTimeoutCount;
    }
}
