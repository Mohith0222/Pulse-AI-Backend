package com.pulseai.service;

import com.pulseai.dto.AiParsedGoalDto;
import com.pulseai.dto.AudienceFilterDto;
import com.pulseai.dto.AudienceResponseDto;
import com.pulseai.dto.CustomerDto;
import com.pulseai.model.Customer;
import com.pulseai.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AudienceService {

    private final CustomerRepository customerRepository;
    private final AiService aiService;

    // ─── AI Mode: parse goal → run filters → explain segment ────────────────
    public AudienceResponseDto buildAudienceFromGoal(String goal) {
        AiParsedGoalDto aiParsed = aiService.parseGoalToFilters(goal);
        log.info("AI parsed goal details: {}", aiParsed);

        AudienceFilterDto filters = AudienceFilterDto.builder()
                .minSpend(aiParsed.getMinSpend())
                .maxSpend(aiParsed.getMaxSpend())
                .minOrders(aiParsed.getMinOrders())
                .maxDaysSinceOrder(aiParsed.getMaxDaysSinceOrder())
                .cities(aiParsed.getCities())
                .categories(aiParsed.getCategories())
                .build();

        AudienceResponseDto response = buildAudienceFromFilters(filters, aiParsed.getReasoning());
        response.setSegmentName(aiParsed.getSegmentName());
        response.setRecommendedChannel(aiParsed.getRecommendedChannel());
        response.setPredictedOpenRate(aiParsed.getPredictedOpenRate());
        response.setPredictedConversionRate(aiParsed.getPredictedConversionRate());
        return response;
    }

    // ─── Advanced Mode: run filters directly ──────────────────────────────────
    public AudienceResponseDto buildAudienceFromFilters(AudienceFilterDto filters) {
        return buildAudienceFromFilters(filters, null);
    }

    private AudienceResponseDto buildAudienceFromFilters(AudienceFilterDto filters, String overrideReason) {
        LocalDate lastOrderCutoff = null;
        if (filters.getMaxDaysSinceOrder() != null) {
            lastOrderCutoff = LocalDate.now().minusDays(filters.getMaxDaysSinceOrder());
        }

        List<Customer> all = customerRepository.findByFilters(
                filters.getMinSpend(),
                filters.getMaxSpend(),
                filters.getMinOrders(),
                lastOrderCutoff
        );

        // Filter by city if specified
        if (filters.getCities() != null && !filters.getCities().isEmpty()) {
            List<String> targetCities = filters.getCities().stream()
                    .map(String::toLowerCase)
                    .toList();
            all = all.stream()
                    .filter(c -> c.getCity() != null && targetCities.contains(c.getCity().toLowerCase()))
                    .collect(Collectors.toList());
        }

        // Filter by category if specified (requires join through orders)
        if (filters.getCategories() != null && !filters.getCategories().isEmpty()) {
            List<String> cats = filters.getCategories().stream()
                    .map(String::toLowerCase)
                    .toList();
            all = all.stream()
                    .filter(c -> c.getOrders() != null && c.getOrders().stream()
                            .anyMatch(o -> cats.contains(o.getCategory().toLowerCase())))
                    .collect(Collectors.toList());
        }

        // Compute stats for segment explanation
        BigDecimal totalAllSpend = customerRepository.findAll().stream()
                .map(c -> c.getTotalSpend() != null ? c.getTotalSpend() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal audienceSpend = all.stream()
                .map(c -> c.getTotalSpend() != null ? c.getTotalSpend() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalCustomers = customerRepository.count();
        double customerPct = totalCustomers > 0 ? (all.size() * 100.0 / totalCustomers) : 0;
        double revenuePct = totalAllSpend.compareTo(BigDecimal.ZERO) > 0
                ? audienceSpend.multiply(BigDecimal.valueOf(100)).divide(totalAllSpend, 1, RoundingMode.HALF_UP).doubleValue()
                : 0;

        String segmentExplanation = String.format(
                "This audience represents %.1f%% of your customers but contributes %.1f%% of total revenue.",
                customerPct, revenuePct
        );

        String audienceReason = overrideReason != null ? overrideReason
                : buildFilterReason(filters, all.size());

        List<CustomerDto> dtos = all.stream().map(this::toDto).collect(Collectors.toList());

        return AudienceResponseDto.builder()
                .customers(dtos)
                .totalCount(all.size())
                .audienceReason(audienceReason)
                .segmentExplanation(segmentExplanation)
                .revenueContributionPct(revenuePct)
                .customerPct(customerPct)
                .totalRevenue(audienceSpend)
                .build();
    }

    private String buildAudienceReason(String goal, AudienceFilterDto filters) {
        StringBuilder sb = new StringBuilder();
        sb.append("Customers selected based on the goal: \"").append(goal).append("\". ");
        if (filters.getMaxDaysSinceOrder() != null)
            sb.append("Last purchase was more than ").append(filters.getMaxDaysSinceOrder()).append(" days ago. ");
        if (filters.getMinSpend() != null)
            sb.append("Total lifetime spend exceeds ₹").append(filters.getMinSpend().toPlainString()).append(". ");
        if (filters.getMinOrders() != null)
            sb.append("Placed at least ").append(filters.getMinOrders()).append(" orders. ");
        if (filters.getCities() != null && !filters.getCities().isEmpty())
            sb.append("Located in: ").append(String.join(", ", filters.getCities())).append(". ");
        return sb.toString().trim();
    }

    private String buildFilterReason(AudienceFilterDto filters, int count) {
        StringBuilder sb = new StringBuilder();
        sb.append("Filtered ").append(count).append(" customers matching: ");
        if (filters.getMinSpend() != null) sb.append("spend ≥ ₹").append(filters.getMinSpend()).append(", ");
        if (filters.getMaxSpend() != null) sb.append("spend ≤ ₹").append(filters.getMaxSpend()).append(", ");
        if (filters.getMinOrders() != null) sb.append("orders ≥ ").append(filters.getMinOrders()).append(", ");
        if (filters.getMaxDaysSinceOrder() != null) sb.append("inactive ≥ ").append(filters.getMaxDaysSinceOrder()).append(" days, ");
        if (filters.getCities() != null && !filters.getCities().isEmpty()) sb.append("cities: ").append(filters.getCities()).append(", ");
        String result = sb.toString();
        return result.endsWith(", ") ? result.substring(0, result.length() - 2) : result;
    }

    public CustomerDto toDto(Customer c) {
        int daysSince = c.getLastOrderDate() != null
                ? (int) ChronoUnit.DAYS.between(c.getLastOrderDate(), LocalDate.now())
                : -1;
        return CustomerDto.builder()
                .id(c.getId())
                .name(c.getName())
                .email(c.getEmail())
                .phone(c.getPhone())
                .city(c.getCity())
                .totalSpend(c.getTotalSpend())
                .orderCount(c.getOrderCount())
                .lastOrderDate(c.getLastOrderDate())
                .createdAt(c.getCreatedAt())
                .daysSinceLastOrder(daysSince)
                .build();
    }
}
