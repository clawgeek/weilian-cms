package com.weilian.cms.activity.mq;

import com.weilian.cms.common.mq.ActivityEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/**
 * 内存事件发布：本地演示无消息队列时使用，仅打印事件。
 * 生产环境由 RabbitMqEventPublisher 覆盖。
 */
@Component
@ConditionalOnMissingBean(name = "rabbitMqEventPublisher")
public class InMemoryEventPublisher implements ActivityEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(InMemoryEventPublisher.class);

    @Override
    public void publishDraw(ActivityEvent event) {
        log.info("[MQ-inmemory] draw event: campaign={} openid={} prize={}",
                event.getActivityId(), event.getOpenid(), event.getPrizeName());
    }

    @Override
    public void publishPrizeGranted(ActivityEvent event) {
        log.info("[MQ-inmemory] prize granted: openid={} prize={}",
                event.getOpenid(), event.getPrizeName());
    }
}
