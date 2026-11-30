package com.weilian.cms.activity.mq;

import com.weilian.cms.common.mq.ActivityEvent;

/**
 * 活动事件发布抽象。生产环境接入 RabbitMQ / RocketMQ，本地演示可降级为内存实现。
 */
public interface ActivityEventPublisher {

    /** 参与/中奖事件，供领奖、大屏、积分等下游订阅。 */
    void publishDraw(ActivityEvent event);

    /** 奖品发放完成事件。 */
    void publishPrizeGranted(ActivityEvent event);
}
