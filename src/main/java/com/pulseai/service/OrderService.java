package com.pulseai.service;

import com.pulseai.dto.OrderCreateDto;
import com.pulseai.model.Customer;
import com.pulseai.model.Order;
import com.pulseai.repository.CustomerRepository;
import com.pulseai.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public Map<String, Object> createOrder(OrderCreateDto request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + request.getCustomerId()));

        Order order = Order.builder()
                .customer(customer)
                .amount(request.getAmount())
                .category(request.getCategory())
                .orderDate(request.getOrderDate())
                .build();

        order = orderRepository.save(order);

        // Update customer statistics dynamically
        customer.setOrderCount((customer.getOrderCount() == null ? 0 : customer.getOrderCount()) + 1);
        BigDecimal currentSpend = customer.getTotalSpend() == null ? BigDecimal.ZERO : customer.getTotalSpend();
        customer.setTotalSpend(currentSpend.add(request.getAmount()));
        
        if (customer.getLastOrderDate() == null || request.getOrderDate().isAfter(customer.getLastOrderDate())) {
            customer.setLastOrderDate(request.getOrderDate());
        }
        
        customerRepository.save(customer);

        return Map.of(
                "success", true,
                "message", "Order ingested successfully",
                "orderId", order.getId()
        );
    }
}
