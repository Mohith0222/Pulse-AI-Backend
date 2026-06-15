package com.pulseai.service;

import com.pulseai.dto.CampaignCreateDto;
import com.pulseai.dto.CampaignDto;
import com.pulseai.dto.CampaignStatusDto;
import com.pulseai.model.Campaign;
import com.pulseai.model.Communication;
import com.pulseai.model.Customer;
import com.pulseai.repository.CampaignRepository;
import com.pulseai.repository.CommunicationRepository;
import com.pulseai.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final CustomerRepository customerRepository;
    private final CommunicationRepository communicationRepository;
    private final AiService aiService;
    private final ChannelService channelService;

    @Transactional
    public CampaignDto createCampaign(CampaignCreateDto request) {
        // 1. Generate campaign content via Gemini
        Map<String, Object> content = aiService.generateCampaignContent(
                request.getGoal(),
                request.getAudienceCustomerIds().size(),
                request.getAudienceReason(),
                request.getSegmentExplanation()
        );

        // 2. Critique the campaign
        Map<String, Object> critique = aiService.criticizeCampaign(
                (String) content.get("message"),
                (String) content.get("channel"),
                request.getAudienceReason(),
                request.getAudienceCustomerIds().size()
        );

        // 3. Build and save the campaign
        List<String> strengths = (List<String>) critique.get("strengths");
        List<String> risks = (List<String>) critique.get("risks");
        List<String> recommendations = (List<String>) critique.get("recommendations");

        Campaign campaign = Campaign.builder()
                .name(request.getName())
                .goal(request.getGoal())
                .status("DRAFT")
                .channel((String) content.get("channel"))
                .subjectLine((String) content.get("subjectLine"))
                .message((String) content.get("message"))
                .cta((String) content.get("cta"))
                .audienceReason(request.getAudienceReason())
                .segmentExplanation(request.getSegmentExplanation())
                .audienceSize(request.getAudienceCustomerIds().size())
                .forecastOpenRate(BigDecimal.valueOf((Double) content.get("forecastOpenRate")))
                .forecastClickRate(BigDecimal.valueOf((Double) content.get("forecastClickRate")))
                .forecastConversionRate(BigDecimal.valueOf((Double) content.get("forecastConversionRate")))
                .criticScore((Integer) critique.get("score"))
                .criticFeedback(critique.containsKey("feedback") ? (String) critique.get("feedback") : "")
                .criticStrengths(strengths != null ? String.join("\n", strengths) : "")
                .criticRisks(risks != null ? String.join("\n", risks) : "")
                .criticRecommendations(recommendations != null ? String.join("\n", recommendations) : "")
                .build();

        campaign = campaignRepository.save(campaign);

        // 4. Create communication records for each audience member
        final Campaign savedCampaign = campaign;
        List<Customer> customers = customerRepository.findAllById(request.getAudienceCustomerIds());
        List<Communication> comms = customers.stream()
                .map(c -> Communication.builder()
                        .campaign(savedCampaign)
                        .customer(c)
                        .status("QUEUED")
                        .build())
                .collect(Collectors.toList());
        communicationRepository.saveAll(comms);

        return toDto(campaign);
    }

    @Transactional
    public CampaignDto updateCampaign(Long id, CampaignDto updateDto) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found: " + id));
        if (updateDto.getMessage() != null) {
            campaign.setMessage(updateDto.getMessage());
        }
        if (updateDto.getSubjectLine() != null) {
            campaign.setSubjectLine(updateDto.getSubjectLine());
        }
        if (updateDto.getCta() != null) {
            campaign.setCta(updateDto.getCta());
        }
        if (updateDto.getChannel() != null) {
            campaign.setChannel(updateDto.getChannel());
        }
        campaign = campaignRepository.save(campaign);
        return toDto(campaign);
    }

    public List<CampaignDto> getAllCampaigns() {
        return campaignRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public CampaignDto getCampaign(Long id) {
        Campaign c = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found: " + id));
        return toDto(c);
    }

    @Transactional
    public void launchCampaign(Long id) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found: " + id));
        campaign.setStatus("ACTIVE");
        campaignRepository.save(campaign);
        // Trigger async execution
        channelService.executeCampaign(id);
    }

    public CampaignStatusDto getCampaignStatus(Long id) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found: " + id));

        List<Object[]> counts = communicationRepository.statusCountsByCampaignId(id);
        Map<String, Long> statusMap = new HashMap<>();
        for (Object[] row : counts) {
            statusMap.put((String) row[0], (Long) row[1]);
        }

        return CampaignStatusDto.builder()
                .campaignId(id)
                .campaignStatus(campaign.getStatus())
                .queued(statusMap.getOrDefault("QUEUED", 0L))
                .sent(statusMap.getOrDefault("SENT", 0L))
                .delivered(statusMap.getOrDefault("DELIVERED", 0L))
                .opened(statusMap.getOrDefault("OPENED", 0L))
                .clicked(statusMap.getOrDefault("CLICKED", 0L))
                .purchased(statusMap.getOrDefault("PURCHASED", 0L))
                .total(campaign.getAudienceSize() != null ? campaign.getAudienceSize() : 0L)
                .build();
    }

    private CampaignDto toDto(Campaign c) {
        return CampaignDto.builder()
                .id(c.getId())
                .name(c.getName())
                .goal(c.getGoal())
                .status(c.getStatus())
                .channel(c.getChannel())
                .subjectLine(c.getSubjectLine())
                .message(c.getMessage())
                .cta(c.getCta())
                .audienceReason(c.getAudienceReason())
                .segmentExplanation(c.getSegmentExplanation())
                .audienceSize(c.getAudienceSize())
                .forecastOpenRate(c.getForecastOpenRate())
                .forecastClickRate(c.getForecastClickRate())
                .forecastConversionRate(c.getForecastConversionRate())
                .criticScore(c.getCriticScore())
                .criticFeedback(c.getCriticFeedback())
                .criticStrengths(c.getCriticStrengths() != null && !c.getCriticStrengths().isEmpty() ? List.of(c.getCriticStrengths().split("\n")) : List.of())
                .criticRisks(c.getCriticRisks() != null && !c.getCriticRisks().isEmpty() ? List.of(c.getCriticRisks().split("\n")) : List.of())
                .criticRecommendations(c.getCriticRecommendations() != null && !c.getCriticRecommendations().isEmpty() ? List.of(c.getCriticRecommendations().split("\n")) : List.of())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
