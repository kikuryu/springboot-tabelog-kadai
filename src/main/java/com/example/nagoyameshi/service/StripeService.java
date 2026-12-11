package com.example.nagoyameshi.service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import com.example.nagoyameshi.entity.User;
import com.example.nagoyameshi.repository.UserRepository;
import com.stripe.Stripe;
import com.stripe.exception.InvalidRequestException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.CustomerCollection;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.StripeObject;
import com.stripe.model.Subscription;
import com.stripe.model.SubscriptionCollection;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.CustomerListParams;
import com.stripe.param.SubscriptionListParams;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class StripeService {
    private static final Logger logger = LoggerFactory.getLogger(StripeService.class);

    @Value("${stripe.api-key:sk_test_dummy}")
    private String stripeApiKey;

    @Value("${stripe.price-id:price_dummy_300yen}")
    private String stripePriceId;

    @Value("${stripe.webhook-secret:whsec_dummy}")
    private String webhookSecret;

    private final UserRepository userRepository;
    private final UserService userService;

    public StripeService(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }

    public String createStripeSessionUrl(User user, HttpServletRequest request) throws StripeException {
        String baseUrl = ServletUriComponentsBuilder.fromRequestUri(request)
            .replacePath(request.getContextPath())
            .replaceQuery(null)
            .build()
            .toUriString();

        SessionCreateParams.Builder paramsBuilder = SessionCreateParams.builder()
            .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
            .setSuccessUrl(baseUrl + "/subscription/success?session_id={CHECKOUT_SESSION_ID}")
            .setCancelUrl(baseUrl + "/subscription/cancel")
            .addLineItem(
                SessionCreateParams.LineItem.builder()
                    .setPrice(stripePriceId)
                    .setQuantity(1L)
                    .build()
            )
            .setClientReferenceId(String.valueOf(user.getId()))
            .putMetadata("userId", String.valueOf(user.getId()))
            .setSubscriptionData(
                SessionCreateParams.SubscriptionData.builder()
                    .putMetadata("userId", String.valueOf(user.getId()))
                    .build()
            );

        String validCustomerId = findValidCustomerId(user.getStripeCustomerId());
        if (validCustomerId != null) {
            paramsBuilder.setCustomer(validCustomerId);
        } else {
            paramsBuilder.setCustomerEmail(user.getEmail());
        }

        Session session = Session.create(paramsBuilder.build());
        return session.getUrl();
    }

    public void processWebhook(String payload, String sigHeader) throws SignatureVerificationException {
        Event event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
        logger.info("Stripe webhook received: type={}, id={}", event.getType(), event.getId());

        if ("checkout.session.completed".equals(event.getType())) {
            handleCheckoutSessionCompleted(event);
        } else if ("customer.subscription.deleted".equals(event.getType())) {
            handleSubscriptionDeleted(event);
        }
    }

    private void handleCheckoutSessionCompleted(Event event) {
        StripeObject stripeObject = deserializeEventObject(event);
        if (!(stripeObject instanceof Session session)) {
            logger.warn("Failed to deserialize checkout.session.completed event: {}", event.getId());
            return;
        }

        String paymentStatus = session.getPaymentStatus();
        if (!"paid".equals(paymentStatus) && !"no_payment_required".equals(paymentStatus)) {
            logger.info("Checkout session {} is not paid yet (status={})", session.getId(), paymentStatus);
            return;
        }

        String userIdStr = null;
        if (session.getMetadata() != null) {
            userIdStr = session.getMetadata().get("userId");
        }
        if (userIdStr == null || userIdStr.isEmpty()) {
            userIdStr = session.getClientReferenceId();
        }

        User user = null;
        if (userIdStr != null && !userIdStr.isEmpty()) {
            try {
                user = userRepository.findById(Integer.valueOf(userIdStr)).orElse(null);
            } catch (NumberFormatException e) {
                logger.warn("Invalid userId in Stripe session metadata: {}", userIdStr);
            }
        }
        if (user == null && session.getCustomerDetails() != null && session.getCustomerDetails().getEmail() != null) {
            user = userRepository.findByEmail(session.getCustomerDetails().getEmail());
        }

        if (user == null) {
            logger.warn("User not found for checkout session: {}", session.getId());
            return;
        }

        String customerId = session.getCustomer();
        userService.updateRoleAndStripeCustomerId(user, "ROLE_PAID", customerId);
        logger.info("Upgraded user {} to ROLE_PAID via Stripe webhook (customer={})", user.getEmail(), customerId);
    }

    private void handleSubscriptionDeleted(Event event) {
        StripeObject stripeObject = deserializeEventObject(event);
        if (!(stripeObject instanceof Subscription subscription)) {
            logger.warn("Failed to deserialize customer.subscription.deleted event: {}", event.getId());
            return;
        }

        String customerId = subscription.getCustomer();
        if (customerId == null || customerId.isEmpty()) {
            return;
        }

        User user = userRepository.findByStripeCustomerId(customerId);
        if (user != null && "ROLE_PAID".equals(user.getRole().getName())) {
            userService.updateRole(user, "ROLE_GENERAL");
            logger.info("Downgraded user {} to ROLE_GENERAL via Stripe webhook (subscription={})", user.getEmail(), subscription.getId());
        }
    }

    public void cancelSubscriptions(User user) throws StripeException {
        Set<String> customerIds = new HashSet<>();

        String validCustomerId = findValidCustomerId(user.getStripeCustomerId());
        if (validCustomerId != null) {
            customerIds.add(validCustomerId);
        }

        CustomerCollection customers = Customer.list(
            CustomerListParams.builder()
                .setEmail(user.getEmail())
                .build()
        );
        for (Customer customer : customers.getData()) {
            if (customer.getId() != null) {
                customerIds.add(customer.getId());
            }
        }

        for (String customerId : customerIds) {
            SubscriptionCollection subscriptions = Subscription.list(
                SubscriptionListParams.builder()
                    .setCustomer(customerId)
                    .build()
            );
            List<Subscription> subscriptionList = subscriptions.getData();
            for (Subscription subscription : subscriptionList) {
                String status = subscription.getStatus();
                if (!"canceled".equals(status) && !"incomplete_expired".equals(status)) {
                    subscription.cancel();
                    logger.info("Canceled Stripe subscription {} for user {}", subscription.getId(), user.getEmail());
                }
            }
        }
    }

    private String findValidCustomerId(String stripeCustomerId) {
        if (stripeCustomerId == null || !stripeCustomerId.startsWith("cus_")) {
            return null;
        }
        try {
            Customer customer = Customer.retrieve(stripeCustomerId);
            if (customer != null && !Boolean.TRUE.equals(customer.getDeleted())) {
                return customer.getId();
            }
        } catch (InvalidRequestException e) {
            logger.info("Stripe customer {} not found in Stripe; falling back to email lookup.", stripeCustomerId);
        } catch (StripeException e) {
            logger.warn("Error retrieving Stripe customer {}: {}", stripeCustomerId, e.getMessage());
        }
        return null;
    }

    private StripeObject deserializeEventObject(Event event) {
        EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
        Optional<StripeObject> obj = deserializer.getObject();
        if (obj.isPresent()) {
            return obj.get();
        }
        try {
            return deserializer.deserializeUnsafe();
        } catch (Exception e) {
            logger.error("Failed to deserialize Stripe event {}: {}", event.getId(), e.getMessage());
            return null;
        }
    }
}
