package com.pulseai.service;

import com.pulseai.dto.InsightsResponseDto;
import com.pulseai.model.Campaign;
import com.pulseai.repository.CampaignRepository;
import com.pulseai.repository.CommunicationRepository;
import com.pulseai.repository.CustomerRepository;
import com.pulseai.repository.EventRepository;
import com.pulseai.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InsightsService {

    private final CampaignRepository campaignRepository;
    private final CommunicationRepository communicationRepository;
    private final EventRepository eventRepository;
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final AiService aiService;

    public InsightsResponseDto getInsights(Long campaignId) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new RuntimeException("Campaign not found: " + campaignId));

        // Get status counts
        List<Object[]> statusCounts = communicationRepository.statusCountsByCampaignId(campaignId);
        Map<String, Long> statusMap = new HashMap<>();
        for (Object[] row : statusCounts) {
            statusMap.put((String) row[0], (Long) row[1]);
        }

        long delivered = statusMap.getOrDefault("DELIVERED", 0L)
                + statusMap.getOrDefault("OPENED", 0L)
                + statusMap.getOrDefault("CLICKED", 0L)
                + statusMap.getOrDefault("PURCHASED", 0L);
        long opened = statusMap.getOrDefault("OPENED", 0L)
                + statusMap.getOrDefault("CLICKED", 0L)
                + statusMap.getOrDefault("PURCHASED", 0L);
        long clicked = statusMap.getOrDefault("CLICKED", 0L)
                + statusMap.getOrDefault("PURCHASED", 0L);
        long purchased = statusMap.getOrDefault("PURCHASED", 0L);

        // Category breakdown
        List<Object[]> catRows = orderRepository.categoryBreakdownForCampaign(campaignId);
        List<InsightsResponseDto.CategoryStatDto> categoryStats = new ArrayList<>();
        List<Map<String, Object>> catForAi = new ArrayList<>();
        for (Object[] row : catRows) {
            categoryStats.add(InsightsResponseDto.CategoryStatDto.builder()
                    .category((String) row[0])
                    .purchaseCount((Long) row[1])
                    .build());
            catForAi.add(Map.of("category", row[0], "purchases", row[1]));
        }

        // Customer behavior facts
        BigDecimal overallAvgSpend = customerRepository.avgLifetimeValue();
        String customerBehaviorDetails = String.format(
            "Overall database average customer spend (LTV): ₹%.2f. " +
            "Campaign targeted audience count: %d. " +
            "Total converters in this campaign: %d. " +
            "Conversion product categories breakdown: %s.",
            overallAvgSpend != null ? overallAvgSpend.doubleValue() : 0.0,
            campaign.getAudienceSize(),
            purchased,
            catForAi.toString()
        );

        // AI insights
        List<String> aiInsights = aiService.generateInsights(
                delivered, opened, clicked, purchased, catForAi, campaign.getGoal(), customerBehaviorDetails
        );

        double openRate = delivered > 0 ? (opened * 100.0 / delivered) : 0;
        double clickRate = opened > 0 ? (clicked * 100.0 / opened) : 0;
        double conversionRate = clicked > 0 ? (purchased * 100.0 / clicked) : 0;

        return InsightsResponseDto.builder()
                .delivered(delivered)
                .opened(opened)
                .clicked(clicked)
                .purchased(purchased)
                .openRate(Math.round(openRate * 10.0) / 10.0)
                .clickRate(Math.round(clickRate * 10.0) / 10.0)
                .conversionRate(Math.round(conversionRate * 10.0) / 10.0)
                .aiInsight(aiInsights.isEmpty() ? "" : aiInsights.get(0))
                .aiInsights(aiInsights)
                .categoryBreakdown(categoryStats)
                .build();
    }
}
