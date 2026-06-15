package com.pulseai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AudienceResponseDto {
    private List<CustomerDto> customers;
    private int totalCount;
    private String audienceReason;
    private String segmentExplanation;
    private double revenueContributionPct;
    private double customerPct;
    private String segmentName;
    private String recommendedChannel;
    private String predictedOpenRate;
    private String predictedConversionRate;
    private BigDecimal totalRevenue;
}
