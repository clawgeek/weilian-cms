package com.weilian.cms.wechat.service;

import com.weilian.cms.wechat.config.WechatProperties;
import com.weilian.cms.wechat.model.WxUser;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 服务号网页授权（OAuth2.0）。
 * 流程参考官方文档：引导跳转授权页获取 code → 后端用 code 换取网页授权 access_token/openid → 拉取用户信息。
 * secret 与 access_token 只在服务端使用，不下发前端。
 */
@Service
public class OAuthService {

    private static final String AUTHORIZE = "https://open.weixin.qq.com/connect/oauth2/authorize";
    private static final String OAUTH_TOKEN = "https://api.weixin.qq.com/sns/oauth2/access_token";
    private static final String USER_INFO = "https://api.weixin.qq.com/sns/userinfo";

    private final WechatProperties properties;
    private final RestTemplate restTemplate;

    public OAuthService(WechatProperties properties, RestTemplate restTemplate) {
        this.properties = properties;
        this.restTemplate = restTemplate;
    }

    /** 生成授权跳转地址，scope=snsapi_userinfo 可获取昵称头像。 */
    public String authorizeUrl(String redirectUri, String state, String scope) {
        String redirect = URLEncoder.encode(redirectUri, StandardCharsets.UTF_8);
        String finalScope = scope == null || scope.isBlank() ? "snsapi_userinfo" : scope;
        return UriComponentsBuilder.fromHttpUrl(AUTHORIZE)
                .queryParam("appid", properties.getAppid())
                .queryParam("redirect_uri", redirect)
                .queryParam("response_type", "code")
                .queryParam("scope", finalScope)
                .queryParam("state", state == null ? "" : state)
                .build(true)
                .toUriString() + "#wechat_redirect";
    }

    /** code 换取网页授权 token 与 openid。 */
    public Map<?, ?> code2Session(String code) {
        Map<?, ?> resp = restTemplate.getForObject(
                OAUTH_TOKEN + "?appid={appid}&secret={secret}&code={code}&grant_type=authorization_code",
                Map.class, properties.getAppid(), properties.getSecret(), code);
        if (resp == null || resp.get("openid") == null) {
            throw new IllegalStateException("网页授权失败: " + resp);
        }
        return resp;
    }

    /** 拉取用户基本信息（需 snsapi_userinfo）。 */
    public WxUser fetchUserInfo(String oauthAccessToken, String openid) {
        Map<?, ?> resp = restTemplate.getForObject(
                USER_INFO + "?access_token={token}&openid={openid}&lang=zh_CN",
                Map.class, oauthAccessToken, openid);
        WxUser user = new WxUser();
        if (resp == null) {
            user.setOpenid(openid);
            return user;
        }
        Object openidValue = resp.get("openid");
        user.setOpenid(openidValue == null ? openid : String.valueOf(openidValue));
        user.setNickname((String) resp.get("nickname"));
        user.setHeadimgurl((String) resp.get("headimgurl"));
        user.setSex(resp.get("sex") == null ? null : String.valueOf(resp.get("sex")));
        user.setProvince((String) resp.get("province"));
        user.setCity((String) resp.get("city"));
        user.setCountry((String) resp.get("country"));
        return user;
    }
}
