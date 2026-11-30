package com.weilian.cms.wechat.service;

import com.weilian.cms.wechat.config.WechatProperties;
import com.weilian.cms.wechat.model.JsSdkConfig;
import com.weilian.cms.wechat.util.SignatureUtil;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.UUID;

/**
 * JS-SDK 签名服务：缓存 jsapi_ticket，为 H5 活动页生成 wx.config 签名参数。
 */
@Service
public class JsSdkService {

    private static final String TICKET_URL = "https://api.weixin.qq.com/cgi-bin/ticket/getticket?access_token={token}&type=jsapi";

    private final WechatProperties properties;
    private final AccessTokenService accessTokenService;
    private final RestTemplate restTemplate;
    private volatile String ticket;
    private volatile long ticketExpireAt;

    public JsSdkService(WechatProperties properties, AccessTokenService accessTokenService, RestTemplate restTemplate) {
        this.properties = properties;
        this.accessTokenService = accessTokenService;
        this.restTemplate = restTemplate;
    }

    private synchronized String getTicket() {
        if (ticket != null && System.currentTimeMillis() < ticketExpireAt) {
            return ticket;
        }
        String token = accessTokenService.getBaseAccessToken();
        Map<?, ?> resp = restTemplate.getForObject(TICKET_URL, Map.class, token);
        if (resp == null || resp.get("ticket") == null) {
            throw new IllegalStateException("获取 jsapi_ticket 失败: " + resp);
        }
        ticket = String.valueOf(resp.get("ticket"));
        int expiresIn = resp.get("expires_in") == null ? 7200 : Integer.parseInt(String.valueOf(resp.get("expires_in")));
        ticketExpireAt = System.currentTimeMillis() + (expiresIn - 200) * 1000L;
        return ticket;
    }

    public JsSdkConfig buildConfig(String pageUrl) {
        String nonceStr = UUID.randomUUID().toString().replace("-", "");
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String raw = "jsapi_ticket=" + getTicket()
                + "&noncestr=" + nonceStr
                + "&timestamp=" + timestamp
                + "&url=" + pageUrl;
        String signature = SignatureUtil.sha1Raw(raw);
        return new JsSdkConfig(properties.getAppid(), timestamp, nonceStr, signature);
    }
}
