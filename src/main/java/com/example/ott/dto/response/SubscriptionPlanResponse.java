package com.example.ott.dto.response;

import com.example.ott.entity.SubscriptionPlan;

import java.math.BigDecimal;
import java.time.Instant;

public record SubscriptionPlanResponse(
        Long id,
        String name,
        BigDecimal price,
        String resolution,
        Integer maxScreens,
        Boolean isActive,
        Instant createdAt
) {
    public static SubscriptionPlanResponse from(SubscriptionPlan plan) {
        if (plan == null) {
            return null;
        }
        return new SubscriptionPlanResponse(
                plan.getId(),
                plan.getName(),
                plan.getPrice(),
                plan.getResolution(),
                plan.getMaxScreens(),
                plan.getIsActive(),
                plan.getCreatedAt()
        );
    }
}
