package com.pulseai.service;

import com.pulseai.dto.CustomerCreateDto;
import com.pulseai.dto.CustomerDto;
import com.pulseai.model.Customer;
import com.pulseai.repository.CampaignRepository;
import com.pulseai.repository.CommunicationRepository;
import com.pulseai.repository.CustomerRepository;
import com.pulseai.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CampaignRepository campaignRepository;
    private final CommunicationRepository communicationRepository;
    private final OrderRepository orderRepository;

    public Map<String, Object> getCustomerStats() {
        long total = customerRepository.countAll();
        BigDecimal avgLtv = customerRepository.avgLifetimeValue();
        long churnRisk = customerRepository.countChurnRisk(LocalDate.now().minusDays(45));
        List<Object[]> topCities = customerRepository.topCities();

        long activeCampaigns = campaignRepository.countByStatus("ACTIVE");
        BigDecimal revenueInfluenced = customerRepository.totalRevenueInfluenced();
        BigDecimal revenueGenerated = orderRepository.totalRevenueGenerated();

        // Calculate global rates
        List<Object[]> counts = communicationRepository.globalStatusCounts();
        Map<String, Long> statusMap = new HashMap<>();
        for (Object[] row : counts) {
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

        double openRate = delivered > 0 ? (opened * 100.0 / delivered) : 0;
        double clickRate = opened > 0 ? (clicked * 100.0 / opened) : 0;
        double conversionRate = clicked > 0 ? (purchased * 100.0 / clicked) : 0;

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCustomers", total);
        stats.put("avgLifetimeValue", avgLtv != null ? avgLtv.setScale(2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO);
        stats.put("churnRisk", churnRisk);
        stats.put("topCity", topCities.isEmpty() ? "N/A" : topCities.get(0)[0]);
        stats.put("activeCampaigns", activeCampaigns);
        stats.put("revenueInfluenced", revenueInfluenced != null ? revenueInfluenced.setScale(2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO);
        stats.put("revenueGenerated", revenueGenerated != null ? revenueGenerated.setScale(2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO);
        stats.put("openRate", Math.round(openRate * 10.0) / 10.0);
        stats.put("clickRate", Math.round(clickRate * 10.0) / 10.0);
        stats.put("conversionRate", Math.round(conversionRate * 10.0) / 10.0);
        return stats;
    }

    public Map<String, Object> getCustomers(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("totalSpend").descending());
        Page<Customer> result;
        if (search != null && !search.isBlank()) {
            result = customerRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(search, search, pageable);
        } else {
            result = customerRepository.findAll(pageable);
        }

        List<CustomerDto> dtos = result.getContent().stream().map(this::toDto).collect(Collectors.toList());
        Map<String, Object> response = new HashMap<>();
        response.put("customers", dtos);
        response.put("totalElements", result.getTotalElements());
        response.put("totalPages", result.getTotalPages());
        response.put("currentPage", page);
        return response;
    }

    public Map<String, Object> getCustomerById(Long id) {
        Customer c = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + id));
        Map<String, Object> result = new HashMap<>();
        result.put("customer", toDto(c));
        result.put("orders", c.getOrders() != null ? c.getOrders() : List.of());
        return result;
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

    @Transactional
    public Map<String, Object> createCustomer(CustomerCreateDto request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Customer with email already exists: " + request.getEmail());
        }

        Customer customer = Customer.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .city(request.getCity())
                .totalSpend(request.getTotalSpend())
                .orderCount(0)
                .lastOrderDate(null)
                .build();

        customer = customerRepository.save(customer);

        return Map.of(
                "success", true,
                "message", "Customer ingested successfully",
                "customerId", customer.getId()
        );
    }
}
