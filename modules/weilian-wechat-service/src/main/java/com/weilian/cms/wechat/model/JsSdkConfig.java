package com.weilian.cms.wechat.model;

/**
 * 前端 wx.config 所需签名参数。
 */
public class JsSdkConfig {

    private String appId;
    private String timestamp;
    private String nonceStr;
    private String signature;

    public JsSdkConfig(String appId, String timestamp, String nonceStr, String signature) {
        this.appId = appId;
        this.timestamp = timestamp;
        this.nonceStr = nonceStr;
        this.signature = signature;
    }

    public String getAppId() {
        return appId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getNonceStr() {
        return nonceStr;
    }

    public String getSignature() {
        return signature;
    }
}
