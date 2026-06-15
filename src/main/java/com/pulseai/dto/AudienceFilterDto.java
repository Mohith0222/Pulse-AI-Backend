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
public class AudienceFilterDto {
    private BigDecimal minSpend;
    private BigDecimal maxSpend;
    private Integer minOrders;
    private Integer maxDaysSinceOrder;
    private List<String> cities;
    private List<String> categories;
}
