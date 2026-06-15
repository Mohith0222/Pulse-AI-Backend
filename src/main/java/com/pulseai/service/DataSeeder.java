package com.pulseai.service;

import com.pulseai.model.Customer;
import com.pulseai.model.Order;
import com.pulseai.repository.CustomerRepository;
import com.pulseai.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Component
@Slf4j
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;


    private static final String[] FIRST_NAMES = {
        "Aarav", "Vivaan", "Aditya", "Vihaan", "Arjun", "Sai", "Reyansh", "Ayaan",
        "Krishna", "Ishaan", "Shaurya", "Atharv", "Advik", "Pranav", "Aarush",
        "Priya", "Ananya", "Divya", "Kavya", "Meera", "Siya", "Naina", "Riya",
        "Pooja", "Sneha", "Shreya", "Tanvi", "Ishita", "Komal", "Simran",
        "Rahul", "Rohit", "Amit", "Vikram", "Suresh", "Ramesh", "Mahesh",
        "Deepak", "Rajesh", "Nikhil", "Karan", "Varun", "Ankur", "Manish",
        "Neha", "Swati", "Ankita", "Preeti", "Sonali", "Radha"
    };

    private static final String[] LAST_NAMES = {
        "Sharma", "Verma", "Singh", "Gupta", "Kumar", "Patel", "Shah", "Mehta",
        "Joshi", "Reddy", "Nair", "Iyer", "Pillai", "Menon", "Bhat",
        "Agarwal", "Bansal", "Goel", "Mittal", "Kapoor", "Malhotra", "Khanna",
        "Jain", "Desai", "Pandey", "Mishra", "Tiwari", "Yadav", "Chauhan"
    };

    private static final String[] CITIES = {
        "Mumbai", "Delhi", "Bangalore", "Chennai", "Pune", "Hyderabad"
    };

    private static final String[] CATEGORIES = {
        "Coffee", "Electronics", "Fashion", "Groceries", "Wellness", "Beauty"
    };

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        long customerCount = customerRepository.count();
        long orderCount = orderRepository.count();

        if (customerCount != 0 || orderCount != 0) {
            log.info("Database is not empty ({} customers, {} orders). Skipping seed.", customerCount, orderCount);
            return;
        }

        log.info("Database is empty. Seeding with initial data...");
        Random random = new Random(42);

        List<Customer> customers = new ArrayList<>();

        for (int i = 0; i < 200; i++) {
            String firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
            String lastName = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
            String name = firstName + " " + lastName;
            String email = (firstName + "." + lastName + i + "@example.com").toLowerCase();
            String phone = "+91" + (9000000000L + random.nextInt(900000000));
            String city = CITIES[random.nextInt(CITIES.length)];

            // Create customer with placeholder values first
            Customer customer = Customer.builder()
                    .name(name)
                    .email(email)
                    .phone(phone)
                    .city(city)
                    .totalSpend(BigDecimal.ZERO)
                    .orderCount(0)
                    .lastOrderDate(null)
                    .createdAt(LocalDateTime.now().minusDays(random.nextInt(365)))
                    .build();

            customers.add(customer);
        }

        customerRepository.saveAll(customers);

        // Generate orders and update customer stats
        List<Order> allOrders = new ArrayList<>();
        for (Customer customer : customers) {
            // 20% of customers are high-value (5-10 orders)
            // 50% are mid-value (2-4 orders)
            // 30% are low-value (0-1 orders)
            int roll = random.nextInt(100);
            int numOrders;
            if (roll < 20) numOrders = 5 + random.nextInt(6);       // high value
            else if (roll < 70) numOrders = 2 + random.nextInt(3);  // mid value
            else numOrders = random.nextInt(2);                       // low value

            BigDecimal totalSpend = BigDecimal.ZERO;
            LocalDate lastOrderDate = null;

            for (int j = 0; j < numOrders; j++) {
                String category = CATEGORIES[random.nextInt(CATEGORIES.length)];
                BigDecimal amount = generateAmount(category, random);

                // Distribute orders over last 180 days
                // Some customers are "inactive" (no recent orders)
                int daysAgo;
                if (j == 0 && random.nextInt(100) < 35) {
                    // 35% of customers have their most recent order >45 days ago
                    daysAgo = 46 + random.nextInt(120);
                } else {
                    daysAgo = random.nextInt(180);
                }
                LocalDate orderDate = LocalDate.now().minusDays(daysAgo);

                Order order = Order.builder()
                        .customer(customer)
                        .amount(amount)
                        .category(category)
                        .orderDate(orderDate)
                        .build();

                allOrders.add(order);
                totalSpend = totalSpend.add(amount);

                if (lastOrderDate == null || orderDate.isAfter(lastOrderDate)) {
                    lastOrderDate = orderDate;
                }
            }

            customer.setTotalSpend(totalSpend);
            customer.setOrderCount(numOrders);
            customer.setLastOrderDate(lastOrderDate != null ? lastOrderDate : LocalDate.now().minusDays(200));
        }

        orderRepository.saveAll(allOrders);
        customerRepository.saveAll(customers); // update denormalized fields

        log.info("Seeded {} customers and {} orders.", customers.size(), allOrders.size());
    }

    private BigDecimal generateAmount(String category, Random random) {
        return switch (category) {
            case "Electronics" -> BigDecimal.valueOf(3000 + random.nextInt(47000));
            case "Fashion"     -> BigDecimal.valueOf(500 + random.nextInt(9500));
            case "Coffee"      -> BigDecimal.valueOf(200 + random.nextInt(800));
            case "Groceries"   -> BigDecimal.valueOf(300 + random.nextInt(2700));
            case "Wellness"    -> BigDecimal.valueOf(800 + random.nextInt(4200));
            case "Beauty"      -> BigDecimal.valueOf(600 + random.nextInt(5400));
            default            -> BigDecimal.valueOf(500 + random.nextInt(4500));
        };
    }
}
