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
public class AiParsedGoalDto {
    private BigDecimal minSpend;
    private BigDecimal maxSpend;
    private Integer minOrders;
    private Integer maxDaysSinceOrder;
    private List<String> cities;
    private List<String> categories;
    
    // Enriched segment parameters from Gemini
    private String segmentName;
    private String reasoning;
    private String recommendedChannel;
    private String predictedOpenRate;
    private String predictedConversionRate;
}
