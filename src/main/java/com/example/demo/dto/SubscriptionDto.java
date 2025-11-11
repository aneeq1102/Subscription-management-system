package com.example.demo.dto;



import com.example.demo.model.Subscription;
import com.example.demo.model.SubscriptionPlan;
import com.example.demo.model.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SubscriptionDto {
    private Long id;
    private SubscriptionPlan plan;
    private String planDisplayName;
    private String planDescription;
    private SubscriptionStatus status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime nextBillingDate;
    private BigDecimal price;
    private Boolean autoRenewal;
    private LocalDateTime createdAt;

    public SubscriptionDto() {}

    public SubscriptionDto(Subscription subscription) {
        this.id = subscription.getId();
        this.plan = subscription.getPlan();
        this.planDisplayName = subscription.getPlan().getDisplayName();
        this.planDescription = subscription.getPlan().getDescription();
        this.status = subscription.getStatus();
        this.startDate = subscription.getStartDate();
        this.endDate = subscription.getEndDate();
        this.nextBillingDate = subscription.getNextBillingDate();
        this.price = subscription.getPrice();
        this.autoRenewal = subscription.getAutoRenewal();
        this.createdAt = subscription.getCreatedAt();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public SubscriptionPlan getPlan() { return plan; }
    public void setPlan(SubscriptionPlan plan) { this.plan = plan; }

    public String getPlanDisplayName() { return planDisplayName; }
    public void setPlanDisplayName(String planDisplayName) { this.planDisplayName = planDisplayName; }

    public String getPlanDescription() { return planDescription; }
    public void setPlanDescription(String planDescription) { this.planDescription = planDescription; }

    public SubscriptionStatus getStatus() { return status; }
    public void setStatus(SubscriptionStatus status) { this.status = status; }

    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }

    public LocalDateTime getNextBillingDate() { return nextBillingDate; }
    public void setNextBillingDate(LocalDateTime nextBillingDate) { this.nextBillingDate = nextBillingDate; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Boolean getAutoRenewal() { return autoRenewal; }
    public void setAutoRenewal(Boolean autoRenewal) { this.autoRenewal = autoRenewal; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
