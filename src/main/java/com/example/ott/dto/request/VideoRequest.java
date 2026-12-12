package com.example.ott.dto.request;

import com.example.ott.entity.VideoType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record VideoRequest(
        @NotBlank(message = "Title is required")
        String title,

        String description,

        @NotNull(message = "Video type is required (MOVIE, SERIES, DOCUMENTARY)")
        VideoType type,

        String genre,

        String posterUrl,

        @NotBlank(message = "Video URL is required")
        String videoUrl,

        @Positive(message = "Release year must be positive")
        Integer releaseYear,

        @Positive(message = "Duration in minutes must be positive")
        Integer durationMinutes
) {
}
