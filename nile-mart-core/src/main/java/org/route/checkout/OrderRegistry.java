package org.route.checkout;

import jakarta.annotation.PreDestroy;
import org.route.common.Money;
import org.route.model.Order;
import org.springframework.stereotype.Component;


import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class OrderRegistry {
    private final Clock clock;
    private final AtomicInteger counter = new AtomicInteger(0);
    // CopyOnWriteArrayList: many reads, few writes, safe across threads
    private final List<Order> orders = new CopyOnWriteArrayList<>();

    public OrderRegistry(Clock clock) {
        this.clock = clock;
    }

    public String nextNumber() {
        return String.format(Locale.US, "NM-%s-%05d",
                LocalDate.now(clock).format(DateTimeFormatter.BASIC_ISO_DATE),
                counter.incrementAndGet());
    }

    public void save(Order order) {
        orders.add(order);
    }

    public Optional<Order> findByNumber(String number) {
        return orders.stream().filter(o -> o.orderNumber().equals(number)).findFirst();
    }

    public List<Order> findAll() {            // newest first
        List<Order> copy = new ArrayList<>(orders);
        Collections.reverse(copy);
        return List.copyOf(copy);
    }

    public BigDecimal revenue() {
        return orders.stream().map(Order::total).reduce(Money.ZERO, BigDecimal::add);
    }

    @PreDestroy
    public void endOfDay() {
        System.out.println("End of day: " + orders.size() + " orders, revenue "
                + Money.format(revenue()) + " EGP.");
    }
}
