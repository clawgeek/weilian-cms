package com.weilian.cms.activity.controller;

import com.weilian.cms.activity.dto.DrawRequest;
import com.weilian.cms.activity.dto.DrawResult;
import com.weilian.cms.activity.entity.Campaign;
import com.weilian.cms.activity.entity.DrawRecord;
import com.weilian.cms.activity.entity.Prize;
import com.weilian.cms.activity.service.CampaignService;
import com.weilian.cms.activity.service.DrawService;
import com.weilian.cms.common.api.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/activity")
public class CampaignController {

    private final CampaignService campaignService;
    private final DrawService drawService;

    public CampaignController(CampaignService campaignService, DrawService drawService) {
        this.campaignService = campaignService;
        this.drawService = drawService;
    }

    // ---------- 后台：活动与奖品配置 ----------

    @PostMapping("/campaign")
    public Result<Campaign> createCampaign(@RequestBody Map<String, Object> body) {
        return Result.ok(campaignService.create(body));
    }

    @GetMapping("/campaign/list")
    public Result<List<Campaign>> listCampaigns() {
        return Result.ok(campaignService.list());
    }

    @GetMapping("/campaign/{id}/prizes")
    public Result<List<Prize>> prizes(@PathVariable Long id) {
        return Result.ok(campaignService.prizes(id));
    }

    @PostMapping("/campaign/{id}/prize")
    public Result<Prize> addPrize(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return Result.ok(campaignService.addPrize(id, body));
    }

    // ---------- H5：参与活动 ----------

    @PostMapping("/draw")
    public Result<DrawResult> draw(@RequestBody DrawRequest request) {
        try {
            return Result.ok(drawService.draw(request));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/record/{id}/settle")
    public Result<DrawResult> settle(@PathVariable Long id) {
        return Result.ok(drawService.settle(id));
    }

    @GetMapping("/records/my")
    public Result<List<DrawRecord>> myRecords(@RequestParam String openid) {
        return Result.ok(drawService.myRecords(openid));
    }

    @GetMapping("/winners/latest")
    public Result<List<DrawRecord>> latestWinners(@RequestParam(name = "limit", defaultValue = "20") int limit) {
        return Result.ok(drawService.latestWinners(limit));
    }
}
