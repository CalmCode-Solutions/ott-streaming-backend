package com.example.ott.dto.request;

import jakarta.validation.constraints.NotNull;

public record SubscribeRequest(
        @NotNull(message = "Plan ID is required")
        Long planId
) {
}
