package com.example.ott.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContinueWatchingResponse {
    private Long videoId;
    private String title;
    private String type;
    private String posterUrl;
    private Integer progressSeconds;
    private Integer durationSeconds;
    private Instant lastWatchedAt;
}