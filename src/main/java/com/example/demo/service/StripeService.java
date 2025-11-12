package com.example.demo.service;


import com.example.demo.model.SubscriptionPlan;
import com.example.demo.model.User;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class StripeService {

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }

    public Customer createCustomer(User user) throws StripeException {
        CustomerCreateParams params = CustomerCreateParams.builder()
                .setName(user.getFirstName() + " " + user.getLastName())
                .setEmail(user.getEmail())
                .putMetadata("user_id", user.getId().toString())
                .build();

        return Customer.create(params);
    }

    public PaymentIntent createSubscriptionPaymentIntent(User user, SubscriptionPlan plan) throws StripeException {
        // Create or get existing customer
        Customer customer = getOrCreateCustomer(user);

        // Convert price to cents (Stripe uses smallest currency unit)
        long amountInCents = plan.getPrice().multiply(BigDecimal.valueOf(100)).longValue();

        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountInCents)
                .setCurrency("usd")
                .setCustomer(customer.getId())
                .putMetadata("user_id", user.getId().toString())
                .putMetadata("subscription_plan", plan.name())
                .putMetadata("payment_type", "new_subscription")
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .build()
                )
                .build();

        return PaymentIntent.create(params);
    }

    public PaymentIntent createUpgradePaymentIntent(User user, SubscriptionPlan currentPlan, SubscriptionPlan newPlan) throws StripeException {
        // Calculate price difference
        BigDecimal priceDifference = newPlan.getPrice().subtract(currentPlan.getPrice());

        if (priceDifference.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("New plan must be more expensive than current plan for upgrade");
        }

        // Get existing customer
        Customer customer = getOrCreateCustomer(user);

        // Convert price difference to cents
        long amountInCents = priceDifference.multiply(BigDecimal.valueOf(100)).longValue();

        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountInCents)
                .setCurrency("usd")
                .setCustomer(customer.getId())
                .putMetadata("user_id", user.getId().toString())
                .putMetadata("current_plan", currentPlan.name())
                .putMetadata("new_plan", newPlan.name())
                .putMetadata("payment_type", "upgrade")
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .build()
                )
                .build();

        return PaymentIntent.create(params);
    }

    private Customer getOrCreateCustomer(User user) throws StripeException {
        // In a real implementation, you'd store the Stripe customer ID with the user
        // For now, we'll create a new customer each time
        // TODO: Add stripe_customer_id field to User entity and check if exists
        return createCustomer(user);
    }

    public Event constructEvent(String payload, String sigHeader, String endpointSecret)
            throws SignatureVerificationException {
        return Webhook.constructEvent(payload, sigHeader, endpointSecret);
    }

    public boolean validateWebhookSignature(String payload, String sigHeader, String endpointSecret) {
        try {
            Webhook.constructEvent(payload, sigHeader, endpointSecret);
            return true;
        } catch (SignatureVerificationException e) {
            return false;
        }
    }


}