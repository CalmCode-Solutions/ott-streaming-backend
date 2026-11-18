package com.example.ott.dto.response;

import com.example.ott.entity.Video;
import com.example.ott.entity.VideoType;

import java.time.Instant;

public record VideoResponse(
        Long id,
        String title,
        String description,
        VideoType type,
        String genre,
        String posterUrl,
        String videoUrl,
        Integer releaseYear,
        Integer durationMinutes,
        Instant createdAt
) {
    public static VideoResponse from(Video video) {
        if (video == null) {
            return null;
        }
        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDescription(),
                video.getType(),
                video.getGenre(),
                video.getPosterUrl(),
                video.getVideoUrl(),
                video.getReleaseYear(),
                video.getDurationMinutes(),
                video.getCreatedAt()
        );
    }
}
