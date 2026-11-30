package com.weilian.cms.wechat.service;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 微信现金红包（商户 V2）参数组装客户端。
 *
 * <p>注意：真实发放红包需在微信支付商户平台开通现金红包产品、配置商户证书与发送 IP，
 * 接口走 HTTPS + 商户证书双向校验；金额单位为「分」，默认 1–200 元，
 * 发送频率默认 30 笔/秒，单用户单日收款上限与个数上限受商户平台风控约束。
 * 参考：微信支付《发放红包接口》文档。本类在演示环境仅做参数校验与报文组装，
 * 不直接发起资金划拨；接入生产时在 send 方法内补全证书加载与 XML 签名。
 */
@Service
public class RedpacketClient {

    /**
     * 组装红包发放报文。
     *
     * @param reOpenid   接收用户在当前公众号下的 openid
     * @param amountFen  金额（分）
     * @param sendName   商户名称
     * @param nickName   提供方名称
     * @param wishing    祝福语
     */
    public Map<String, Object> prepare(String reOpenid, int amountFen, String sendName, String nickName, String wishing) {
        if (amountFen < 100 || amountFen > 20000) {
            throw new IllegalArgumentException("红包金额须在 1–200 元之间（单位：分）");
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("re_openid", reOpenid);
        payload.put("total_amount", amountFen);
        payload.put("min_value", amountFen);
        payload.put("max_value", amountFen);
        payload.put("send_name", sendName);
        payload.put("nick_name", nickName);
        payload.put("wishing", wishing == null ? "恭喜发财" : wishing);
        payload.put("total_num", 1);
        payload.put("client_ip", "127.0.0.1");
        payload.put("act_name", "营销活动红包");
        return payload;
    }
}
