package com.example.ott.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.sql.ConnectionBuilder;

@Entity
@Table(name = "user_favorites")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@IdClass(UserFavorite.UserFavoriteId.class)
public class UserFavorite {

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "video_id", nullable = false)
    private Video video;

    public static ConnectionBuilder builder() {

    }

    public Object getVideo() {
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class UserFavoriteId implements Serializable {
        private Long user;
        private Long video;
    }
}
