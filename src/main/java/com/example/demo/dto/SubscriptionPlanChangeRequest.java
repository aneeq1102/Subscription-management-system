package com.example.demo.dto;


import com.example.demo.model.SubscriptionPlan;
import jakarta.validation.constraints.NotNull;

public class SubscriptionPlanChangeRequest {
    @NotNull
    private SubscriptionPlan plan;

    public SubscriptionPlanChangeRequest() {}

    public SubscriptionPlanChangeRequest(SubscriptionPlan plan) {
        this.plan = plan;
    }

    // Getters and Setters
    public SubscriptionPlan getPlan() { return plan; }
    public void setPlan(SubscriptionPlan plan) { this.plan = plan; }
}
