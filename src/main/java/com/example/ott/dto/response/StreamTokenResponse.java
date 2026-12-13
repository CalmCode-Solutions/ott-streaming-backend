package com.example.ott.dto.response;

import java.time.Instant;

public record StreamTokenResponse(
        Long videoId,
        String streamUrl,
        String token,
        Instant expiresAt
) {
}