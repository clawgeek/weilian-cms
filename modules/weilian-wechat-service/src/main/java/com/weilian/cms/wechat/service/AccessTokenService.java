package com.weilian.cms.wechat.service;

import com.weilian.cms.wechat.config.WechatProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 基础 access_token 缓存服务。
 * 单机演示使用内存缓存；高可用部署应替换为 Redis 集群，并在多实例间通过分布式锁串行刷新，
 * 避免各实例同时刷新导致旧 token 失效。
 */
@Service
public class AccessTokenService {

    private static final Logger log = LoggerFactory.getLogger(AccessTokenService.class);
    private static final String TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid={appid}&secret={secret}";

    private final WechatProperties properties;
    private final RestTemplate restTemplate;
    private final Map<String, TokenHolder> cache = new ConcurrentHashMap<>();

    public AccessTokenService(WechatProperties properties, RestTemplate restTemplate) {
        this.properties = properties;
        this.restTemplate = restTemplate;
    }

    public synchronized String getBaseAccessToken() {
        TokenHolder holder = cache.get("base");
        if (holder != null && holder.valid()) {
            return holder.token;
        }
        Map<?, ?> resp = restTemplate.getForObject(TOKEN_URL, Map.class,
                properties.getAppid(), properties.getSecret());
        if (resp == null || resp.get("access_token") == null) {
            throw new IllegalStateException("获取 access_token 失败: " + resp);
        }
        String token = String.valueOf(resp.get("access_token"));
        int expiresIn = resp.get("expires_in") == null ? 7200 : Integer.parseInt(String.valueOf(resp.get("expires_in")));
        cache.put("base", new TokenHolder(token, System.currentTimeMillis() + (expiresIn - 200) * 1000L));
        log.info("刷新公众号 access_token 成功");
        return token;
    }

    private static final class TokenHolder {
        final String token;
        final long expireAt;

        TokenHolder(String token, long expireAt) {
            this.token = token;
            this.expireAt = expireAt;
        }

        boolean valid() {
            return System.currentTimeMillis() < expireAt;
        }
    }
}
