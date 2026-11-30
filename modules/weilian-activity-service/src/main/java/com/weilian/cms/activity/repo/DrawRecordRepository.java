package com.weilian.cms.activity.repo;

import com.weilian.cms.activity.entity.DrawRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DrawRecordRepository extends JpaRepository<DrawRecord, Long> {

    Optional<DrawRecord> findByBizNo(String bizNo);

    long countByCampaignIdAndOpenidAndCreatedAtAfter(Long campaignId, String openid, LocalDateTime after);

    List<DrawRecord> findTop50ByOpenidOrderByCreatedAtDesc(String openid);

    List<DrawRecord> findTop50ByOrderByCreatedAtDesc();
}
