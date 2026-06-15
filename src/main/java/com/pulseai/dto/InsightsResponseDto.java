package com.pulseai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsightsResponseDto {
    private long delivered;
    private long opened;
    private long clicked;
    private long purchased;
    private double openRate;
    private double clickRate;
    private double conversionRate;
    private String aiInsight;
    private List<String> aiInsights;
    private List<CategoryStatDto> categoryBreakdown;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryStatDto {
        private String category;
        private long purchaseCount;
    }
}
