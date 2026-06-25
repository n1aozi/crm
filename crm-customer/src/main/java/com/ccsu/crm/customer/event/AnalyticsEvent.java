/**
 * @author hellowolrd  2026/06/25 08:45
 * @description: 统计分析事件，用于在事务提交后异步触发统计缓存刷新
 */
package com.ccsu.crm.customer.event;

import com.ccsu.crm.common.mq.dto.AnalyticsEventDto;
import org.springframework.context.ApplicationEvent;

/**
 * 统计分析事件
 * 携带 AnalyticsEventDto，在事务提交后由 AnalyticsEventPublisher 监听并发送到 RabbitMQ
 */
public class AnalyticsEvent extends ApplicationEvent {

    private static final long serialVersionUID = 1L;

    private final AnalyticsEventDto dto;

    public AnalyticsEvent(Object source, AnalyticsEventDto dto) {
        super(source);
        this.dto = dto;
    }

    public AnalyticsEventDto getDto() {
        return dto;
    }
}
