package com.example.demo.service;


import com.example.demo.dto.SubscriptionDto;
import com.example.demo.dto.SubscriptionPlanDto;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.*;
import com.example.demo.repository.PaymentRepository;
import com.example.demo.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class SubscriptionService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserService userService;

    public List<SubscriptionPlanDto> getAllPlans() {
        return Arrays.stream(SubscriptionPlan.values())
                .map(plan -> new SubscriptionPlanDto(
                        plan.name(),
                        plan.getDisplayName(),
                        plan.getDescription(),
                        plan.getPrice()
                ))
                .collect(Collectors.toList());
    }

    public SubscriptionDto getCurrentUserSubscription() {
        User user = userService.getCurrentUser();

        Optional<Subscription> subscription = subscriptionRepository.findByUser(user);
        if (subscription.isEmpty()) {
            throw new ResourceNotFoundException("No subscription found for current user");
        }

        return new SubscriptionDto(subscription.get());
    }

    public SubscriptionDto createSubscription(SubscriptionPlan plan) {
        User user = userService.getCurrentUser();

        // Check if user already has an active subscription
        Optional<Subscription> existingSubscription = subscriptionRepository.findByUser(user);
        if (existingSubscription.isPresent() &&
                existingSubscription.get().getStatus() == SubscriptionStatus.ACTIVE) {
            throw new RuntimeException("User already has an active subscription");
        }

        Subscription subscription = new Subscription(user, plan);
        subscription.setNextBillingDate(LocalDateTime.now().plusMonths(1));

        Subscription savedSubscription = subscriptionRepository.save(subscription);
        return new SubscriptionDto(savedSubscription);
    }

    public SubscriptionDto upgradeSubscription(SubscriptionPlan newPlan) {
        User user = userService.getCurrentUser();

        Subscription subscription = subscriptionRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("No subscription found for current user"));

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new RuntimeException("Cannot upgrade inactive subscription");
        }

        SubscriptionPlan currentPlan = subscription.getPlan();

        // Check if it's actually an upgrade
        if (newPlan.ordinal() <= currentPlan.ordinal()) {
            throw new RuntimeException("New plan must be higher tier than current plan");
        }

        subscription.setPlan(newPlan);
        subscription.setPrice(newPlan.getPrice());

        Subscription updatedSubscription = subscriptionRepository.save(subscription);
        return new SubscriptionDto(updatedSubscription);
    }

    public SubscriptionDto downgradeSubscription(SubscriptionPlan newPlan) {
        User user = userService.getCurrentUser();

        Subscription subscription = subscriptionRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("No subscription found for current user"));

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new RuntimeException("Cannot downgrade inactive subscription");
        }

        SubscriptionPlan currentPlan = subscription.getPlan();

        // Check if it's actually a downgrade
        if (newPlan.ordinal() >= currentPlan.ordinal()) {
            throw new RuntimeException("New plan must be lower tier than current plan");
        }

        subscription.setPlan(newPlan);
        subscription.setPrice(newPlan.getPrice());

        Subscription updatedSubscription = subscriptionRepository.save(subscription);
        return new SubscriptionDto(updatedSubscription);
    }

    public SubscriptionDto changePlan(SubscriptionPlan newPlan) {
        User user = userService.getCurrentUser();

        Subscription subscription = subscriptionRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("No subscription found for current user"));

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new RuntimeException("Cannot change plan for inactive subscription");
        }

        subscription.setPlan(newPlan);
        subscription.setPrice(newPlan.getPrice());

        Subscription updatedSubscription = subscriptionRepository.save(subscription);
        return new SubscriptionDto(updatedSubscription);
    }

    public void cancelSubscription() {
        User user = userService.getCurrentUser();

        Subscription subscription = subscriptionRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("No subscription found for current user"));

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new RuntimeException("Cannot cancel inactive subscription");
        }

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setEndDate(LocalDateTime.now());
        subscription.setAutoRenewal(false);

        subscriptionRepository.save(subscription);
    }

    public SubscriptionDto reactivateSubscription() {
        User user = userService.getCurrentUser();

        Subscription subscription = subscriptionRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("No subscription found for current user"));

        if (subscription.getStatus() != SubscriptionStatus.CANCELLED) {
            throw new RuntimeException("Can only reactivate cancelled subscriptions");
        }

        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setEndDate(null);
        subscription.setNextBillingDate(LocalDateTime.now().plusMonths(1));
        subscription.setAutoRenewal(true);

        Subscription reactivatedSubscription = subscriptionRepository.save(subscription);
        return new SubscriptionDto(reactivatedSubscription);
    }

    public void toggleAutoRenewal() {
        User user = userService.getCurrentUser();

        Subscription subscription = subscriptionRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("No subscription found for current user"));

        subscription.setAutoRenewal(!subscription.getAutoRenewal());
        subscriptionRepository.save(subscription);
    }

    // payment related methods below

    public boolean hasActiveSubscription(User user) {
        Optional<Subscription> subscription = subscriptionRepository.findByUser(user);
        return subscription.isPresent() && subscription.get().getStatus() == SubscriptionStatus.ACTIVE;
    }

    public SubscriptionDto createSubscriptionAfterPayment(User user, SubscriptionPlan plan, String stripePaymentIntentId) {
        // Check if user already has an active subscription
        Optional<Subscription> existingSubscription = subscriptionRepository.findByUser(user);
        if (existingSubscription.isPresent() &&
                existingSubscription.get().getStatus() == SubscriptionStatus.ACTIVE) {
            throw new RuntimeException("User already has an active subscription");
        }

        Subscription subscription = new Subscription(user, plan);
        subscription.setNextBillingDate(LocalDateTime.now().plusMonths(1));
        // TODO: Add stripe_subscription_id field to Subscription entity
        // subscription.setStripeSubscriptionId(stripePaymentIntentId);

        Subscription savedSubscription = subscriptionRepository.save(subscription);
        return new SubscriptionDto(savedSubscription);
    }

    public void processUpgradeAfterPayment(User user, String stripePaymentIntentId) {
        // Get the payment to determine the new plan
        Payment payment = paymentRepository.findByStripePaymentIntentId(stripePaymentIntentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        // For now, we'll need to determine the new plan from the payment amount
        // In a real implementation, you'd store this in payment metadata
        Subscription subscription = subscriptionRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("No subscription found for user"));

        // This is a simplified approach - in production, store the intended plan in payment metadata
        BigDecimal priceDifference = payment.getAmount();
        SubscriptionPlan currentPlan = subscription.getPlan();

        // Determine new plan based on current plan and price difference
        SubscriptionPlan newPlan = determineNewPlanFromUpgrade(currentPlan, priceDifference);

        subscription.setPlan(newPlan);
        subscription.setPrice(newPlan.getPrice());
        subscriptionRepository.save(subscription);
    }

    private SubscriptionPlan determineNewPlanFromUpgrade(SubscriptionPlan currentPlan, BigDecimal priceDifference) {
        // This is simplified logic - in production, store the target plan in payment metadata
        BigDecimal newPrice = currentPlan.getPrice().add(priceDifference);

        for (SubscriptionPlan plan : SubscriptionPlan.values()) {
            if (plan.getPrice().compareTo(newPrice) == 0) {
                return plan;
            }
        }

        throw new RuntimeException("Unable to determine new plan from price difference");
    }
}
