package com.machine.starter.mq.producer.event;

import com.machine.sdk.base.tool.UUIDv7;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BrandIndexChangedEvent {

    /**
     * 事件ID（UUIDv7），便于链路追踪
     */
    private String eventId;

    /**
     * 品牌ID（索引文档主键）
     */
    private String brandId;

    /**
     * 变更发生时间
     */
    private Long occurredAt;

    public static BrandIndexChangedEvent of(String brandId) {
        BrandIndexChangedEvent event = new BrandIndexChangedEvent();
        event.setEventId(UUIDv7.generateWithoutDashes());
        event.setBrandId(brandId);
        event.setOccurredAt(System.currentTimeMillis());
        return event;
    }

}
