package com.example.ott.dto.response;

public record AdminStatsResponse(
        long totalUsers,
        long activeSubscriptions,
        long totalVideos,
        long totalChannels
) {
}
