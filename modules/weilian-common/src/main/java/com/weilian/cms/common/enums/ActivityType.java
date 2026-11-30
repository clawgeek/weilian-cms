package com.weilian.cms.common.enums;

/**
 * 营销活动类型。
 */
public enum ActivityType {

    /** 抢红包 */
    REDPACKET("redpacket"),
    /** 大转盘抽奖 */
    ROULETTE("roulette"),
    /** 开盲盒 */
    BLIND_BOX("blind_box");

    private final String code;

    ActivityType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ActivityType of(String code) {
        for (ActivityType t : values()) {
            if (t.code.equalsIgnoreCase(code)) {
                return t;
            }
        }
        throw new IllegalArgumentException("未知活动类型: " + code);
    }
}
