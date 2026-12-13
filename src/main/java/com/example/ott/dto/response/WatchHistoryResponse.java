package com.example.ott.dto.response;

import com.example.ott.entity.WatchHistory;

import java.time.Instant;

public record WatchHistoryResponse<VideoResponse>(
        Long id,
        VideoResponse video,
        Integer progressSeconds,
        Integer durationSeconds,
        double progressPercentage,
        Instant lastWatchedAt
) {
    public static WatchHistoryResponse from(WatchHistory history) {
        int progress = history.getProgressSeconds() != null ? history.getProgressSeconds() : 0;
        int duration = history.getDurationSeconds() != null ? history.getDurationSeconds() : 0;
        double pct = duration > 0 ? Math.min(100.0, (progress * 100.0) / duration) : 0.0;

        return new WatchHistoryResponse(
                history.getId(),
                VideoResponse.from(history.getVideo()),
                progress,
                duration,
                Math.round(pct * 10.0) / 10.0,
                history.getLastWatchedAt()
        );
    }
}