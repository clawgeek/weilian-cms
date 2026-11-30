package com.weilian.cms.screen.mq;

import com.weilian.cms.common.mq.MqTopics;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 大屏服务队列绑定：订阅活动抽奖与发奖事件。仅在 MQ 类型为 rabbit 时装配。
 */
@Configuration
@ConditionalOnProperty(name = "weilian.mq.type", havingValue = "rabbit")
public class ScreenRabbitConfig {

    @Bean
    public Queue screenQueue() {
        return new Queue("weilian.screen.queue", true);
    }

    @Bean
    public TopicExchange activityExchange() {
        return new TopicExchange(MqTopics.EXCHANGE_ACTIVITY, true, false);
    }

    @Bean
    public Binding drawBinding(Queue screenQueue, TopicExchange activityExchange) {
        return BindingBuilder.bind(screenQueue).to(activityExchange).with(MqTopics.ROUTING_DRAW);
    }

    @Bean
    public Binding grantedBinding(Queue screenQueue, TopicExchange activityExchange) {
        return BindingBuilder.bind(screenQueue).to(activityExchange).with(MqTopics.ROUTING_PRIZE_GRANTED);
    }
}
