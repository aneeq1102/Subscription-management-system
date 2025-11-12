package com.example.demo.service;


import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WebhookService {

    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);

    @Autowired
    private PaymentService paymentService;

    public void handleWebhookEvent(Event event) {
        logger.info("Received webhook event: {}", event.getType());

        switch (event.getType()) {
            case "payment_intent.succeeded":
                handlePaymentIntentSucceeded(event);
                break;
            case "payment_intent.payment_failed":
                handlePaymentIntentFailed(event);
                break;
            default:
                logger.warn("Unhandled webhook event type: {}", event.getType());
        }
    }

    private void handlePaymentIntentSucceeded(Event event) {
        try {
            StripeObject stripeObject = event.getDataObjectDeserializer().getObject().orElse(null);
            if (stripeObject instanceof PaymentIntent) {
                PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
                logger.info("Payment succeeded for PaymentIntent: {}", paymentIntent.getId());

                paymentService.handleSuccessfulPayment(paymentIntent.getId());
            }
        } catch (Exception e) {
            logger.error("Error handling payment_intent.succeeded webhook", e);
            throw new RuntimeException("Failed to process successful payment", e);
        }
    }

    private void handlePaymentIntentFailed(Event event) {
        try {
            StripeObject stripeObject = event.getDataObjectDeserializer().getObject().orElse(null);
            if (stripeObject instanceof PaymentIntent) {
                PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
                logger.info("Payment failed for PaymentIntent: {}", paymentIntent.getId());

                paymentService.handleFailedPayment(paymentIntent.getId());
            }
        } catch (Exception e) {
            logger.error("Error handling payment_intent.payment_failed webhook", e);
            throw new RuntimeException("Failed to process failed payment", e);
        }
    }
}