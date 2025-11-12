package com.example.demo.service;



import com.example.demo.dto.PaymentIntentResponse;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Payment;
import com.example.demo.model.SubscriptionPlan;
import com.example.demo.model.User;
import com.example.demo.repository.PaymentRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class PaymentService {

    @Autowired
    private StripeService stripeService;

    @Autowired
    private UserService userService;

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private PaymentRepository paymentRepository;

    public PaymentIntentResponse createSubscriptionPaymentIntent(SubscriptionPlan plan) throws StripeException {
        User user = userService.getCurrentUser();

        // Check if user already has an active subscription
        if (subscriptionService.hasActiveSubscription(user)) {
            throw new RuntimeException("User already has an active subscription");
        }

        PaymentIntent paymentIntent = stripeService.createSubscriptionPaymentIntent(user, plan);

        // Create pending payment record
        Payment payment = new Payment();
        payment.setUser(user);
        payment.setStripePaymentIntentId(paymentIntent.getId());
        payment.setAmount(plan.getPrice());
        payment.setCurrency("USD");
        payment.setStatus("PENDING");
        payment.setPaymentType("NEW_SUBSCRIPTION");
        paymentRepository.save(payment);

        return new PaymentIntentResponse(
                paymentIntent.getClientSecret(),
                plan.getPrice(),
                "USD"
        );
    }

    public PaymentIntentResponse createUpgradePaymentIntent(SubscriptionPlan newPlan) throws StripeException {
        User user = userService.getCurrentUser();

        // Get current subscription
        var currentSubscription = subscriptionService.getCurrentUserSubscription();
        SubscriptionPlan currentPlan = currentSubscription.getPlan();

        // Calculate price difference
        BigDecimal priceDifference = newPlan.getPrice().subtract(currentPlan.getPrice());

        if (priceDifference.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("New plan must be more expensive than current plan");
        }

        PaymentIntent paymentIntent = stripeService.createUpgradePaymentIntent(user, currentPlan, newPlan);

        // Create pending payment record
        Payment payment = new Payment();
        payment.setUser(user);
        payment.setStripePaymentIntentId(paymentIntent.getId());
        payment.setAmount(priceDifference);
        payment.setCurrency("USD");
        payment.setStatus("PENDING");
        payment.setPaymentType("UPGRADE");
        paymentRepository.save(payment);

        return new PaymentIntentResponse(
                paymentIntent.getClientSecret(),
                priceDifference,
                "USD"
        );
    }

    public void handleSuccessfulPayment(String paymentIntentId) {
        Payment payment = paymentRepository.findByStripePaymentIntentId(paymentIntentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        payment.setStatus("SUCCEEDED");
        paymentRepository.save(payment);

        // Process the subscription based on payment type
        if ("NEW_SUBSCRIPTION".equals(payment.getPaymentType())) {
            // Extract plan from payment metadata or payment amount
            SubscriptionPlan plan = determinePlanFromAmount(payment.getAmount());
            subscriptionService.createSubscriptionAfterPayment(payment.getUser(), plan, paymentIntentId);
        } else if ("UPGRADE".equals(payment.getPaymentType())) {
            // Handle upgrade after payment
            subscriptionService.processUpgradeAfterPayment(payment.getUser(), paymentIntentId);
        }
    }

    public void handleFailedPayment(String paymentIntentId) {
        Payment payment = paymentRepository.findByStripePaymentIntentId(paymentIntentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        payment.setStatus("FAILED");
        paymentRepository.save(payment);

        // TODO: Notify user of failed payment
        // TODO: Implement retry logic if needed
    }

    private SubscriptionPlan determinePlanFromAmount(BigDecimal amount) {
        for (SubscriptionPlan plan : SubscriptionPlan.values()) {
            if (plan.getPrice().compareTo(amount) == 0) {
                return plan;
            }
        }
        throw new RuntimeException("Unable to determine plan from payment amount");
    }
}