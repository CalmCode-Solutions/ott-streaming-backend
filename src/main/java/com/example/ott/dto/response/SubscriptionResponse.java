package com.example.ott.dto.response;

import com.example.ott.entity.Subscription;
import com.example.ott.entity.SubscriptionStatus;

import java.time.Instant;

public record SubscriptionResponse(
        Long id,
        Long userId,
        SubscriptionPlanResponse plan,
        SubscriptionStatus status,
        Instant startDate,
        Instant endDate
) {
    public static SubscriptionResponse from(Subscription sub) {
        if (sub == null) {
            return null;
        }
        return new SubscriptionResponse(
                sub.getId(),
                sub.getUser() != null ? sub.getUser().getId() : null,
                SubscriptionPlanResponse.from(sub.getPlan()),
                sub.getStatus(),
                sub.getStartDate(),
                sub.getEndDate()
        );
    }
}
