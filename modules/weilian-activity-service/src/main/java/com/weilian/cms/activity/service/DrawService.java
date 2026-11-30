package com.weilian.cms.activity.service;

import com.weilian.cms.activity.dto.DrawRequest;
import com.weilian.cms.activity.dto.DrawResult;
import com.weilian.cms.activity.entity.Campaign;
import com.weilian.cms.activity.entity.DrawRecord;
import com.weilian.cms.activity.entity.Prize;
import com.weilian.cms.activity.mq.ActivityEventPublisher;
import com.weilian.cms.activity.repo.CampaignRepository;
import com.weilian.cms.activity.repo.DrawRecordRepository;
import com.weilian.cms.activity.repo.PrizeRepository;
import com.weilian.cms.common.mq.ActivityEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 抽奖核心引擎：活动校验 → 幂等判重 → 每日限次 → 权重随机 → 原子扣库存 → 落库 → 发布 MQ 事件。
 * 参考开源抽奖项目的通用做法：奖品库存与中奖概率在服务端控制，前端只负责动画与展示。
 */
@Service
public class DrawService {

    private final CampaignRepository campaignRepo;
    private final PrizeRepository prizeRepo;
    private final DrawRecordRepository recordRepo;
    private final ActivityEventPublisher publisher;

    public DrawService(CampaignRepository campaignRepo,
                        PrizeRepository prizeRepo,
                        DrawRecordRepository recordRepo,
                        ActivityEventPublisher publisher) {
        this.campaignRepo = campaignRepo;
        this.prizeRepo = prizeRepo;
        this.recordRepo = recordRepo;
        this.publisher = publisher;
    }

    @Transactional
    public DrawResult draw(DrawRequest req) {
        Campaign campaign = campaignRepo.findById(req.getCampaignId())
                .orElseThrow(() -> new IllegalArgumentException("活动不存在"));
        validateWindow(campaign);

        String bizNo = campaign.getId() + ":" + req.getOpenid() + ":"
                + (req.getRequestId() == null || req.getRequestId().isBlank()
                    ? UUID.randomUUID() : req.getRequestId());

        Optional<DrawRecord> existed = recordRepo.findByBizNo(bizNo);
        if (existed.isPresent()) {
            return toResult(existed.get(), "重复参与，返回上次结果");
        }

        long today = recordRepo.countByCampaignIdAndOpenidAndCreatedAtAfter(
                campaign.getId(), req.getOpenid(), LocalDateTime.now().toLocalDate().atStartOfDay());
        if (today >= campaign.getDailyLimit()) {
            throw new IllegalStateException("今日参与次数已达上限");
        }

        Prize won = drawPrize(campaign.getId());

        DrawRecord record = new DrawRecord();
        record.setBizNo(bizNo);
        record.setCampaignId(campaign.getId());
        record.setOpenid(req.getOpenid());
        record.setNickname(req.getNickname());
        record.setPrizeCode(won.getCode());
        record.setPrizeName(won.getName());
        record.setPrizeType(won.getPrizeType());
        record.setAmount(won.getAmount());
        record.setStatus("WIN");
        record = recordRepo.save(record);

        publisher.publishDraw(toEvent(record, campaign));

        String message = "NOTHING".equals(won.getPrizeType()) ? "谢谢参与，下次再来" : "恭喜中奖";
        return toResult(record, message);
    }

    @Transactional
    public DrawResult settle(Long recordId) {
        DrawRecord record = recordRepo.findById(recordId)
                .orElseThrow(() -> new IllegalArgumentException("记录不存在"));
        record.setStatus("SETTLED");
        record = recordRepo.save(record);
        Campaign campaign = campaignRepo.findById(record.getCampaignId()).orElse(null);
        publisher.publishPrizeGranted(toEvent(record, campaign));
        return toResult(record, "奖品已发放");
    }

    public List<DrawRecord> myRecords(String openid) {
        return recordRepo.findTop50ByOpenidOrderByCreatedAtDesc(openid);
    }

    public List<DrawRecord> latestWinners(int limit) {
        List<DrawRecord> all = recordRepo.findTop50ByOrderByCreatedAtDesc();
        return all.stream().limit(limit).toList();
    }

    private Prize drawPrize(Long campaignId) {
        List<Prize> pool = new ArrayList<>(prizeRepo.findByCampaignIdAndRemainStockGreaterThan(campaignId, 0));
        for (int attempt = 0; attempt < 3 && !pool.isEmpty(); attempt++) {
            Prize candidate = weightedPick(pool);
            if (candidate != null && prizeRepo.deductStock(candidate.getId()) > 0) {
                return candidate;
            }
            pool.remove(candidate);
        }
        Prize nothing = new Prize();
        nothing.setCode("NOTHING");
        nothing.setName("谢谢参与");
        nothing.setPrizeType("NOTHING");
        nothing.setAmount(0);
        return nothing;
    }

    private Prize weightedPick(List<Prize> pool) {
        int total = pool.stream().mapToInt(Prize::getWeight).sum();
        if (total <= 0) {
            return pool.get(0);
        }
        int roll = (int) (Math.random() * total);
        int cursor = 0;
        for (Prize p : pool) {
            cursor += p.getWeight();
            if (roll < cursor) {
                return p;
            }
        }
        return pool.get(pool.size() - 1);
    }

    private void validateWindow(Campaign campaign) {
        if (!"ONLINE".equals(campaign.getStatus())) {
            throw new IllegalStateException("活动未上线");
        }
        LocalDateTime now = LocalDateTime.now();
        if (campaign.getStartTime() != null && now.isBefore(campaign.getStartTime())) {
            throw new IllegalStateException("活动尚未开始");
        }
        if (campaign.getEndTime() != null && now.isAfter(campaign.getEndTime())) {
            throw new IllegalStateException("活动已结束");
        }
    }

    private ActivityEvent toEvent(DrawRecord record, Campaign campaign) {
        ActivityEvent event = new ActivityEvent();
        event.setEventId(record.getBizNo());
        event.setActivityId(String.valueOf(record.getCampaignId()));
        event.setActivityType(campaign == null ? null : campaign.getType());
        event.setOpenid(record.getOpenid());
        event.setNickname(record.getNickname());
        event.setPrizeCode(record.getPrizeCode());
        event.setPrizeName(record.getPrizeName());
        event.setPrizeType(record.getPrizeType());
        event.setAmount(record.getAmount());
        event.setTimestamp(System.currentTimeMillis());
        return event;
    }

    private DrawResult toResult(DrawRecord record, String message) {
        return new DrawResult(record.getId(), record.getCampaignId(), record.getPrizeCode(),
                record.getPrizeName(), record.getPrizeType(), record.getAmount(), 0, message);
    }
}
