package com.pulseai.repository;

import com.pulseai.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    @Query("SELECT e FROM Event e WHERE e.communication.campaign.id = :campaignId")
    List<Event> findByCampaignId(@Param("campaignId") Long campaignId);

    @Query("SELECT e.type, COUNT(e) FROM Event e WHERE e.communication.campaign.id = :campaignId GROUP BY e.type")
    List<Object[]> eventCountsByCampaignId(@Param("campaignId") Long campaignId);

    boolean existsByCommunicationIdAndType(Long communicationId, String type);
}
