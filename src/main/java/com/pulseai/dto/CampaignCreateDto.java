package com.pulseai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignCreateDto {
    private String name;
    private String goal;
    private List<Long> audienceCustomerIds;
    private String audienceReason;
    private String segmentExplanation;
    private double audienceRevenueContributionPct;
    private double audienceCustomerPct;
}
