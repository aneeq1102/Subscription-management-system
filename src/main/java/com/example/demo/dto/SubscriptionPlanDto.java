package com.example.demo.dto;

import java.math.BigDecimal;

public class SubscriptionPlanDto {
    private String code;
    private String displayName;
    private String description;
    private BigDecimal price;

    public SubscriptionPlanDto() {}

    public SubscriptionPlanDto(String code, String displayName, String description, BigDecimal price) {
        this.code = code;
        this.displayName = displayName;
        this.description = description;
        this.price = price;
    }

    // Getters and Setters
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}
