package com.example.demo.model;

import java.math.BigDecimal;

public enum SubscriptionPlan {
    BASIC(new BigDecimal("8.99"), "Basic Plan", "Watch on 1 screen at a time in Standard Definition"),
    STANDARD(new BigDecimal("13.99"), "Standard Plan", "Watch on 2 screens at a time in High Definition"),
    PREMIUM(new BigDecimal("17.99"), "Premium Plan", "Watch on 4 screens at a time in Ultra High Definition");

    private final BigDecimal price;
    private final String displayName;
    private final String description;

    SubscriptionPlan(BigDecimal price, String displayName, String description) {
        this.price = price;
        this.displayName = displayName;
        this.description = description;
    }

    public BigDecimal getPrice() { return price; }
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
}
