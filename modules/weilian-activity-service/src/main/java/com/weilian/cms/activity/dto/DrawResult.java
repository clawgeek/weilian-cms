package com.weilian.cms.activity.dto;

public class DrawResult {

    private Long recordId;
    private Long campaignId;
    private String prizeCode;
    private String prizeName;
    private String prizeType;
    private int amount;
    private int wheelIndex;
    private String message;

    public DrawResult() {
    }

    public DrawResult(Long recordId, Long campaignId, String prizeCode, String prizeName,
                      String prizeType, int amount, int wheelIndex, String message) {
        this.recordId = recordId;
        this.campaignId = campaignId;
        this.prizeCode = prizeCode;
        this.prizeName = prizeName;
        this.prizeType = prizeType;
        this.amount = amount;
        this.wheelIndex = wheelIndex;
        this.message = message;
    }

    public Long getRecordId() {
        return recordId;
    }

    public Long getCampaignId() {
        return campaignId;
    }

    public String getPrizeCode() {
        return prizeCode;
    }

    public String getPrizeName() {
        return prizeName;
    }

    public String getPrizeType() {
        return prizeType;
    }

    public int getAmount() {
        return amount;
    }

    public int getWheelIndex() {
        return wheelIndex;
    }

    public String getMessage() {
        return message;
    }
}
