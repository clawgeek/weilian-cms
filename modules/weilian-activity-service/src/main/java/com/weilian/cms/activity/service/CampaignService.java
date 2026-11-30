package com.weilian.cms.activity.service;

import com.weilian.cms.activity.entity.Campaign;
import com.weilian.cms.activity.entity.Prize;
import com.weilian.cms.activity.repo.CampaignRepository;
import com.weilian.cms.activity.repo.PrizeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepo;
    private final PrizeRepository prizeRepo;

    public CampaignService(CampaignRepository campaignRepo, PrizeRepository prizeRepo) {
        this.campaignRepo = campaignRepo;
        this.prizeRepo = prizeRepo;
    }

    @Transactional
    public Campaign create(Map<String, Object> body) {
        Campaign c = new Campaign();
        c.setCode((String) body.getOrDefault("code", "C" + System.currentTimeMillis()));
        c.setType((String) body.get("type"));
        c.setTitle((String) body.get("title"));
        c.setDailyLimit(body.get("dailyLimit") == null ? 1 : Integer.parseInt(String.valueOf(body.get("dailyLimit"))));
        c.setStatus("ONLINE");
        return campaignRepo.save(c);
    }

    @Transactional
    public Prize addPrize(Long campaignId, Map<String, Object> body) {
        Campaign campaign = campaignRepo.findById(campaignId)
                .orElseThrow(() -> new IllegalArgumentException("活动不存在"));
        Prize p = new Prize();
        p.setCampaignId(campaign.getId());
        p.setCode((String) body.getOrDefault("code", "P" + System.currentTimeMillis()));
        p.setName((String) body.get("name"));
        p.setPrizeType((String) body.get("prizeType"));
        p.setWeight(body.get("weight") == null ? 1 : Integer.parseInt(String.valueOf(body.get("weight"))));
        int stock = body.get("totalStock") == null ? 0 : Integer.parseInt(String.valueOf(body.get("totalStock")));
        p.setTotalStock(stock);
        p.setRemainStock(stock);
        p.setAmount(body.get("amount") == null ? 0 : Integer.parseInt(String.valueOf(body.get("amount"))));
        p.setWheelIndex(body.get("wheelIndex") == null ? 0 : Integer.parseInt(String.valueOf(body.get("wheelIndex"))));
        return prizeRepo.save(p);
    }

    public List<Campaign> list() {
        return campaignRepo.findAll();
    }

    public List<Prize> prizes(Long campaignId) {
        return prizeRepo.findByCampaignId(campaignId);
    }
}
