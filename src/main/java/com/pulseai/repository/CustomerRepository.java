package com.pulseai.repository;

import com.pulseai.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Page<Customer> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String name, String email, Pageable pageable);

    @Query(value = "SELECT * FROM customers WHERE " +
           "(cast(:minSpend as numeric) IS NULL OR total_spend >= :minSpend) AND " +
           "(cast(:maxSpend as numeric) IS NULL OR total_spend <= :maxSpend) AND " +
           "(cast(:minOrders as integer) IS NULL OR order_count >= :minOrders) AND " +
           "(cast(:lastOrderBefore as date) IS NULL OR last_order_date <= :lastOrderBefore)",
           nativeQuery = true)
    List<Customer> findByFilters(
            @Param("minSpend") BigDecimal minSpend,
            @Param("maxSpend") BigDecimal maxSpend,
            @Param("minOrders") Integer minOrders,
            @Param("lastOrderBefore") LocalDate lastOrderBefore);

    @Query("SELECT c FROM Customer c WHERE c.lastOrderDate <= :cutoff")
    List<Customer> findInactiveCustomers(@Param("cutoff") LocalDate cutoff);

    @Query("SELECT COUNT(c) FROM Customer c")
    long countAll();

    @Query("SELECT AVG(c.totalSpend) FROM Customer c WHERE c.totalSpend > 0")
    BigDecimal avgLifetimeValue();

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.lastOrderDate <= :cutoff")
    long countChurnRisk(@Param("cutoff") LocalDate cutoff);

    @Query("SELECT c.city, COUNT(c) FROM Customer c GROUP BY c.city ORDER BY COUNT(c) DESC")
    List<Object[]> topCities();

    @Query("SELECT COALESCE(SUM(c.totalSpend), 0) FROM Customer c WHERE c.id IN " +
           "(SELECT DISTINCT comm.customer.id FROM Communication comm)")
    BigDecimal totalRevenueInfluenced();

    boolean existsByEmail(String email);
}
