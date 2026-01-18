package org.food.cqrs;

import java.util.concurrent.atomic.AtomicInteger;

public class CustomerIdGenerator {
    private static final AtomicInteger counter = new AtomicInteger(1000);

    public static String generateCustomerId() {
        return "CUST" + counter.getAndIncrement();
    }

    public static String generateAnonymousCustomerId() {
        return "GUEST" + counter.getAndIncrement();
    }
}