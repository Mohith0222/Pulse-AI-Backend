package com.pulseai.repository;

import com.pulseai.model.Communication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommunicationRepository extends JpaRepository<Communication, Long> {

    List<Communication> findByCampaignId(Long campaignId);

    @Query("SELECT c FROM Communication c WHERE c.campaign.id = :campaignId AND c.status = :status")
    List<Communication> findByCampaignIdAndStatus(@Param("campaignId") Long campaignId, @Param("status") String status);

    @Query("SELECT c.status, COUNT(c) FROM Communication c WHERE c.campaign.id = :campaignId GROUP BY c.status")
    List<Object[]> statusCountsByCampaignId(@Param("campaignId") Long campaignId);

    @Modifying
    @Query("UPDATE Communication c SET c.status = :status WHERE c.campaign.id = :campaignId AND c.status = :currentStatus")
    int bulkUpdateStatus(@Param("campaignId") Long campaignId,
                         @Param("currentStatus") String currentStatus,
                         @Param("status") String status);

    @Modifying
    @Query("UPDATE Communication c SET c.status = :status WHERE c.id IN :ids")
    int updateStatusByIds(@Param("ids") List<Long> ids, @Param("status") String status);

    @Query("SELECT c.status, COUNT(c) FROM Communication c GROUP BY c.status")
    List<Object[]> globalStatusCounts();
}
