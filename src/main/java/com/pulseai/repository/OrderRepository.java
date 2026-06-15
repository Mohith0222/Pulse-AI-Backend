package com.pulseai.repository;

import com.pulseai.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerIdOrderByOrderDateDesc(Long customerId);

    @Query("SELECT o.category, COUNT(o), SUM(o.amount) FROM Order o GROUP BY o.category")
    List<Object[]> categoryBreakdown();

    @Query("SELECT o.category, COUNT(o) FROM Order o " +
           "JOIN Communication comm ON comm.customer.id = o.customer.id " +
           "JOIN Event e ON e.communication.id = comm.id " +
           "WHERE comm.campaign.id = :campaignId AND e.type = 'PURCHASE' " +
           "GROUP BY o.category ORDER BY COUNT(o) DESC")
    List<Object[]> categoryBreakdownForCampaign(@Param("campaignId") Long campaignId);

    @Query("SELECT COALESCE(SUM(o.amount), 0) FROM Order o " +
           "JOIN Communication comm ON comm.customer.id = o.customer.id " +
           "JOIN Event e ON e.communication.id = comm.id " +
           "WHERE e.type = 'PURCHASE'")
    java.math.BigDecimal totalRevenueGenerated();

    long countByCategory(String category);
}

