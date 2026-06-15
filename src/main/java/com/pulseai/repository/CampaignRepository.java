package com.pulseai.repository;

import com.pulseai.model.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    List<Campaign> findAllByOrderByCreatedAtDesc();

    @Query("SELECT SUM(c.totalSpend) FROM Customer c WHERE c.id IN " +
           "(SELECT comm.customer.id FROM Communication comm WHERE comm.campaign.id = :campaignId)")
    java.math.BigDecimal totalAudienceSpend(@Param("campaignId") Long campaignId);

    long countByStatus(String status);
}
