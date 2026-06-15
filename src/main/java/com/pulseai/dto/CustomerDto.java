package com.pulseai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDto {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String city;
    private BigDecimal totalSpend;
    private Integer orderCount;
    private LocalDate lastOrderDate;
    private LocalDateTime createdAt;
    private Integer daysSinceLastOrder;
}
