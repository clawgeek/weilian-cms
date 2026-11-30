package com.weilian.cms.screen.controller;

import com.weilian.cms.common.api.Result;
import com.weilian.cms.screen.ws.ScreenWebSocketHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/screen")
public class ScreenController {

    private final ScreenWebSocketHandler handler;

    public ScreenController(ScreenWebSocketHandler handler) {
        this.handler = handler;
    }

    /** 大屏初始状态：在线人数 + 最近中奖。 */
    @GetMapping("/state")
    public Result<Map<String, Object>> state() {
        return Result.ok(Map.of(
                "online", handler.onlineCount(),
                "winners", handler.recentWinners()));
    }

    /** 发送弹幕并广播到所有大屏连接。 */
    @PostMapping("/barrage")
    public Result<Boolean> barrage(@RequestBody Map<String, String> body) {
        handler.broadcastBarrage(body.getOrDefault("nickname", "热心用户"), body.getOrDefault("text", ""));
        return Result.ok(true);
    }
}
