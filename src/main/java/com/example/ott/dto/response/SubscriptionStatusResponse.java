package com.example.ott.dto.response;

public record SubscriptionStatusResponse(
        boolean hasActiveSubscription,
        SubscriptionResponse activeSubscription,
        String message
) {
    public static SubscriptionStatusResponse active(SubscriptionResponse activeSubscription) {
        return new SubscriptionStatusResponse(true, activeSubscription, "User has an active subscription");
    }

    public static SubscriptionStatusResponse inactive(String message) {
        return new SubscriptionStatusResponse(false, null, message);
    }
}
