package com.example.ott.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record SubscriptionPlanRequest(
        @NotBlank(message = "Plan name is required")
        String name,

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be positive")
        BigDecimal price,

        @NotBlank(message = "Resolution is required")
        String resolution,

        @Positive(message = "Max screens must be at least 1")
        Integer maxScreens,

        Boolean isActive
) {
}
