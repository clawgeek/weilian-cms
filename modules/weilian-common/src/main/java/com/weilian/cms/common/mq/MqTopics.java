package com.weilian.cms.common.mq;

/**
 * 消息队列 Topic / 路由键约定。
 * 交换机统一使用 topic 类型，便于按活动类型订阅。
 */
public final class MqTopics {

    private MqTopics() {
    }

    public static final String EXCHANGE_ACTIVITY = "weilian.activity.exchange";
    public static final String EXCHANGE_SCREEN = "weilian.screen.exchange";

    /** 抽奖/参与事件：活动服务产生，领奖与大屏订阅 */
    public static final String ROUTING_DRAW = "activity.draw";
    /** 奖品发放结果：领奖服务/红包客户端回写 */
    public static final String ROUTING_PRIZE_GRANTED = "activity.prize.granted";
    /** 大屏广播：最新中奖、弹幕、在线人数 */
    public static final String ROUTING_SCREEN_BROADCAST = "screen.broadcast";
}
