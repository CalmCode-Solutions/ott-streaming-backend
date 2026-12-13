package com.example.ott.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ChannelRequest(
        @NotBlank(message = "Channel name is required")
        String name,

        String category,

        @NotBlank(message = "Stream URL is required")
        String streamUrl,

        String logoUrl,

        Boolean isActive
) {
}
