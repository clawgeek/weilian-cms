package com.weilian.cms.screen.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.weilian.cms.common.mq.ActivityEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * 互动大屏 WebSocket 处理器：维护在线会话，广播在线人数、中奖播报与弹幕。
 * 高可用部署时大屏状态可落到 Redis Pub/Sub，多实例间同步。
 */
@Component
public class ScreenWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(ScreenWebSocketHandler.class);
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    private final ConcurrentLinkedDeque<ActivityEvent> recentWinners = new ConcurrentLinkedDeque<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        broadcastOnline();
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        broadcastOnline();
    }

    public int onlineCount() {
        return sessions.size();
    }

    public java.util.List<ActivityEvent> recentWinners() {
        return java.util.List.copyOf(recentWinners);
    }

    public void broadcastWinner(ActivityEvent event) {
        recentWinners.addFirst(event);
        while (recentWinners.size() > 50) {
            recentWinners.removeLast();
        }
        broadcast(Map.of("type", "winner", "data", event));
    }

    public void broadcastBarrage(String nickname, String text) {
        broadcast(Map.of("type", "barrage", "data", Map.of("nickname", nickname, "text", text)));
    }

    private void broadcastOnline() {
        broadcast(Map.of("type", "online", "data", Map.of("count", sessions.size())));
    }

    private void broadcast(Map<String, Object> payload) {
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            log.error("大屏消息序列化失败", e);
            return;
        }
        TextMessage message = new TextMessage(json);
        sessions.forEach(s -> {
            try {
                if (s.isOpen()) {
                    s.sendMessage(message);
                }
            } catch (Exception e) {
                log.warn("大屏消息推送失败: {}", e.getMessage());
            }
        });
    }
}
