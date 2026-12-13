package com.example.ott.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProgressRequest {

    @NotNull(message = "videoId is required")
    private Long videoId;

    @NotNull(message = "progressSeconds is required")
    @Min(value = 0, message = "progressSeconds cannot be negative")
    private Integer progressSeconds;

    @Min(value = 0, message = "durationSeconds cannot be negative")
    private Integer durationSeconds;

    public int getDurationSeconds() {

    }

    public double getProgressSeconds() {

    }

    public Long getVideoId() {

    }
}
