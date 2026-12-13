package com.example.ott.entity;

import jakarta.persistence.*;
import lombok.*;

import java.sql.ConnectionBuilder;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "watch_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WatchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "video_id", nullable = false)
    private Video video;

    @Column(name = "progress_seconds", nullable = false)
    @Builder.Default
    private Integer progressSeconds = 0;

    @Column(name = "duration_seconds", nullable = false)
    @Builder.Default
    private Integer durationSeconds = 0;

    @Column(name = "last_watched_at", nullable = false)
    @Builder.Default
    private LocalDateTime lastWatchedAt = LocalDateTime.now();

    public static ConnectionBuilder builder() {
    }

    public int getProgressSeconds() {
    }

    public int getDurationSeconds() {
    }

    public Long getId() {
    }

    public Object getVideo() {
    }

    public Instant getLastWatchedAt() {
    }

    public void setDurationSeconds(int resolvedDuration) {

    }

    public void setProgressSeconds(int resolvedProgress) {

    }

    public void setLastWatchedAt(LocalDateTime now) {

    }
}
