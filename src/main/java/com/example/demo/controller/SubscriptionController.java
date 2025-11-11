package com.example.demo.controller;


import com.example.demo.dto.SubscriptionDto;
import com.example.demo.dto.SubscriptionPlanChangeRequest;
import com.example.demo.dto.SubscriptionPlanDto;
import com.example.demo.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    @Autowired
    private SubscriptionService subscriptionService;

    @GetMapping("/plans")
    public ResponseEntity<List<SubscriptionPlanDto>> getAllPlans() {
        List<SubscriptionPlanDto> plans = subscriptionService.getAllPlans();
        return ResponseEntity.ok(plans);
    }

    @GetMapping("/current")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<SubscriptionDto> getCurrentUserSubscription() {
        SubscriptionDto subscription = subscriptionService.getCurrentUserSubscription();
        return ResponseEntity.ok(subscription);
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<SubscriptionDto> createSubscription(@Valid @RequestBody SubscriptionPlanChangeRequest request) {
        SubscriptionDto subscription = subscriptionService.createSubscription(request.getPlan());
        return ResponseEntity.ok(subscription);
    }

    @PutMapping("/upgrade")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<SubscriptionDto> upgradeSubscription(@Valid @RequestBody SubscriptionPlanChangeRequest request) {
        SubscriptionDto subscription = subscriptionService.upgradeSubscription(request.getPlan());
        return ResponseEntity.ok(subscription);
    }

    @PutMapping("/downgrade")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<SubscriptionDto> downgradeSubscription(@Valid @RequestBody SubscriptionPlanChangeRequest request) {
        SubscriptionDto subscription = subscriptionService.downgradeSubscription(request.getPlan());
        return ResponseEntity.ok(subscription);
    }

    @PutMapping("/change-plan")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<SubscriptionDto> changePlan(@Valid @RequestBody SubscriptionPlanChangeRequest request) {
        SubscriptionDto subscription = subscriptionService.changePlan(request.getPlan());
        return ResponseEntity.ok(subscription);
    }

    @PostMapping("/cancel")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, String>> cancelSubscription() {
        subscriptionService.cancelSubscription();

        Map<String, String> response = new HashMap<>();
        response.put("message", "Subscription cancelled successfully!");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reactivate")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<SubscriptionDto> reactivateSubscription() {
        SubscriptionDto subscription = subscriptionService.reactivateSubscription();
        return ResponseEntity.ok(subscription);
    }

    @PostMapping("/toggle-auto-renewal")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, String>> toggleAutoRenewal() {
        subscriptionService.toggleAutoRenewal();

        Map<String, String> response = new HashMap<>();
        response.put("message", "Auto-renewal setting updated successfully!");
        return ResponseEntity.ok(response);
    }
}
