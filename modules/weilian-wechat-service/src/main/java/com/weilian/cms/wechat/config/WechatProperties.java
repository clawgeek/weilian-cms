package com.weilian.cms.wechat.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 服务号接入配置。生产环境应从配置中心 / 密钥管理服务读取，禁止硬编码到前端。
 */
@ConfigurationProperties(prefix = "weilian.wechat")
public class WechatProperties {

    /** 服务号 AppID */
    private String appid;
    /** 服务号 AppSecret（仅服务端保存） */
    private String secret;
    /** 服务器配置 Token */
    private String token;
    /** 消息加解密密钥（安全模式使用） */
    private String encodingAesKey;
    /** 网页授权回调基础地址 */
    private String oauthRedirectBase;

    public String getAppid() {
        return appid;
    }

    public void setAppid(String appid) {
        this.appid = appid;
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getEncodingAesKey() {
        return encodingAesKey;
    }

    public void setEncodingAesKey(String encodingAesKey) {
        this.encodingAesKey = encodingAesKey;
    }

    public String getOauthRedirectBase() {
        return oauthRedirectBase;
    }

    public void setOauthRedirectBase(String oauthRedirectBase) {
        this.oauthRedirectBase = oauthRedirectBase;
    }
}
