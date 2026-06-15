package com.pulseai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignDto {
    private Long id;
    private String name;
    private String goal;
    private String status;
    private String channel;
    private String message;
    private String audienceReason;
    private String segmentExplanation;
    private Integer audienceSize;
    private BigDecimal forecastOpenRate;
    private BigDecimal forecastClickRate;
    private BigDecimal forecastConversionRate;
    private String subjectLine;
    private String cta;
    private Integer criticScore;
    private String criticFeedback;
    private List<String> criticStrengths;
    private List<String> criticRisks;
    private List<String> criticRecommendations;
    private LocalDateTime createdAt;
    private List<Long> audienceCustomerIds;
}
