package com.weilian.cms.activity.repo;

import com.weilian.cms.activity.entity.Prize;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PrizeRepository extends JpaRepository<Prize, Long> {

    List<Prize> findByCampaignId(Long campaignId);

    List<Prize> findByCampaignIdAndRemainStockGreaterThan(Long campaignId, int stock);

    /**
     * 原子扣减库存：仅当剩余库存大于 0 时扣减，返回影响行数，防止超发。
     */
    @Modifying
    @Query("update Prize p set p.remainStock = p.remainStock - 1 " +
            "where p.id = :prizeId and p.remainStock > 0")
    int deductStock(@Param("prizeId") Long prizeId);
}
