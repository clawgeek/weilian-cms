package com.weilian.cms.wechat.controller;

import com.weilian.cms.common.api.Result;
import com.weilian.cms.wechat.model.JsSdkConfig;
import com.weilian.cms.wechat.model.WxUser;
import com.weilian.cms.wechat.service.JsSdkService;
import com.weilian.cms.wechat.service.OAuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 网页授权与 JS-SDK 配置接口。
 */
@RestController
@RequestMapping("/wechat")
public class OAuthController {

    private final OAuthService oAuthService;
    private final JsSdkService jsSdkService;

    public OAuthController(OAuthService oAuthService, JsSdkService jsSdkService) {
        this.oAuthService = oAuthService;
        this.jsSdkService = jsSdkService;
    }

    /** 生成微信授权跳转地址。 */
    @GetMapping("/oauth/url")
    public Result<String> oauthUrl(@RequestParam(name = "redirectUri") String redirectUri,
                                    @RequestParam(name = "state", required = false) String state,
                                    @RequestParam(name = "scope", required = false) String scope) {
        return Result.ok(oAuthService.authorizeUrl(redirectUri, state, scope));
    }

    /** 授权回调：code 换 openid 与用户信息。 */
    @GetMapping("/oauth/callback")
    public Result<WxUser> callback(@RequestParam(name = "code") String code,
                                   @RequestParam(name = "state", required = false) String state) {
        Map<?, ?> token = oAuthService.code2Session(code);
        String oauthToken = String.valueOf(token.get("access_token"));
        String openid = String.valueOf(token.get("openid"));
        WxUser user = oAuthService.fetchUserInfo(oauthToken, openid);
        return Result.ok(user);
    }

    /** 生成 JS-SDK wx.config 签名参数。 */
    @GetMapping("/jsconfig")
    public Result<JsSdkConfig> jsConfig(@RequestParam(name = "url") String url) {
        return Result.ok(jsSdkService.buildConfig(url));
    }
}
