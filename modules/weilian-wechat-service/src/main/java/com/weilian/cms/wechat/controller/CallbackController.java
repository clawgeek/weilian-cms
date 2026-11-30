package com.weilian.cms.wechat.controller;

import com.weilian.cms.wechat.config.WechatProperties;
import com.weilian.cms.wechat.util.SignatureUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * 公众号服务器配置回调：GET 完成 URL 校验，POST 接收消息与事件推送。
 * 签名规则：token、timestamp、nonce（安全模式再加 encrypt）字典序排序拼接后 SHA1。
 */
@RestController
@RequestMapping("/wechat/callback")
public class CallbackController {

    private static final Logger log = LoggerFactory.getLogger(CallbackController.class);
    private final WechatProperties properties;

    public CallbackController(WechatProperties properties) {
        this.properties = properties;
    }

    @GetMapping
    public String verify(@RequestParam(name = "signature") String signature,
                         @RequestParam(name = "timestamp") String timestamp,
                         @RequestParam(name = "nonce") String nonce,
                         @RequestParam(name = "echostr", required = false) String echostr) {
        if (SignatureUtil.check(signature, properties.getToken(), timestamp, nonce, null)) {
            return echostr == null ? "" : echostr;
        }
        log.warn("回调签名校验失败");
        return "invalid signature";
    }

    @PostMapping(produces = MediaType.APPLICATION_XML_VALUE)
    public String receive(@RequestBody(required = false) String body) {
        String fromUser = "openid";
        String toUser = "gh_id";
        String msgType = "text";
        String content = "欢迎参与微联CMS营销活动，回复「红包」「转盘」「盲盒」参与活动。";
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(body == null ? new byte[0] : body.getBytes(StandardCharsets.UTF_8)));
            Element root = doc.getDocumentElement();
            fromUser = text(root, "FromUserName", fromUser);
            toUser = text(root, "ToUserName", toUser);
            msgType = text(root, "MsgType", msgType);
            String event = text(root, "Event", "");
            if ("subscribe".equals(event)) {
                content = "感谢关注！回复「红包」抢现金红包，回复「转盘」参与大转盘，回复「盲盒」开惊喜盲盒。";
            }
            log.info("收到公众号消息 from={} type={} event={}", fromUser, msgType, event);
        } catch (Exception e) {
            log.error("解析公众号消息失败", e);
        }
        return buildTextReply(toUser, fromUser, content);
    }

    private String text(Element root, String tag, String fallback) {
        if (root.getElementsByTagName(tag).getLength() == 0) {
            return fallback;
        }
        return root.getElementsByTagName(tag).item(0).getTextContent();
    }

    private String buildTextReply(String toUser, String fromUser, String content) {
        return "<xml>"
                + "<ToUserName><![CDATA[" + fromUser + "]]></ToUserName>"
                + "<FromUserName><![CDATA[" + toUser + "]]></FromUserName>"
                + "<CreateTime>" + System.currentTimeMillis() / 1000 + "</CreateTime>"
                + "<MsgType><![CDATA[text]]></MsgType>"
                + "<Content><![CDATA[" + content + "]]></Content>"
                + "</xml>";
    }
}
