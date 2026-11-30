package com.weilian.cms.activity.mq;

import com.weilian.cms.common.mq.ActivityEvent;
import com.weilian.cms.common.mq.MqTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ 事件发布。通过 topic 交换机按路由键订阅，
 * 大屏服务、领奖/积分服务各自监听独立队列，实现服务间解耦与削峰。
 */
@Component("rabbitMqEventPublisher")
@ConditionalOnProperty(name = "weilian.mq.type", havingValue = "rabbit")
public class RabbitMqEventPublisher implements ActivityEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitMqEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public RabbitMqEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publishDraw(ActivityEvent event) {
        try {
            rabbitTemplate.convertAndSend(MqTopics.EXCHANGE_ACTIVITY, MqTopics.ROUTING_DRAW, event);
        } catch (Exception e) {
            log.error("发布抽奖事件失败，降级记录日志", e);
        }
    }

    @Override
    public void publishPrizeGranted(ActivityEvent event) {
        try {
            rabbitTemplate.convertAndSend(MqTopics.EXCHANGE_ACTIVITY, MqTopics.ROUTING_PRIZE_GRANTED, event);
        } catch (Exception e) {
            log.error("发奖事件发布失败", e);
        }
    }
}
