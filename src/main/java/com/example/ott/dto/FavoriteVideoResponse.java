package com.example.ott.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteVideoResponse {
    private Long id;
    private String title;
    private String type;
    private String genre;
    private String posterUrl;
    private Integer durationMinutes;
}
