package com.example.ott.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record WatchProgressRequest(
        @NotNull(message = "Video ID is required")
        Long videoId,

        @NotNull(message = "Progress seconds is required")
        @Min(value = 0, message = "Progress seconds cannot be negative")
        Integer progressSeconds,

        @NotNull(message = "Duration seconds is required")
        @Min(value = 0, message = "Duration seconds cannot be negative")
        Integer durationSeconds
) {
}
