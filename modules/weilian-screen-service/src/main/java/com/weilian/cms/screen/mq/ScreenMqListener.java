package com.weilian.cms.screen.mq;

import com.weilian.cms.common.mq.ActivityEvent;
import com.weilian.cms.screen.ws.ScreenWebSocketHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 监听活动事件，中奖后推送到互动大屏。
 */
@Component
@ConditionalOnProperty(name = "weilian.mq.type", havingValue = "rabbit")
public class ScreenMqListener {

    private final ScreenWebSocketHandler handler;

    public ScreenMqListener(ScreenWebSocketHandler handler) {
        this.handler = handler;
    }

    @RabbitListener(queues = "weilian.screen.queue")
    public void onActivityEvent(ActivityEvent event) {
        handler.broadcastWinner(event);
    }
}
