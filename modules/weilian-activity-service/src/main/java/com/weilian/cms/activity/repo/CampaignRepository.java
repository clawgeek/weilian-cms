package com.weilian.cms.activity.repo;

import com.weilian.cms.activity.entity.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    Optional<Campaign> findByCode(String code);

    List<Campaign> findByStatusOrderByIdDesc(String status);
}
