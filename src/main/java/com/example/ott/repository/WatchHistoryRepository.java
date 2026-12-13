package com.example.ott.repository;

import com.example.ott.entity.WatchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WatchHistoryRepository extends JpaRepository<WatchHistory, Long> {

    Optional<WatchHistory> findByUserIdAndVideoId(Long userId, Long videoId);

    List<WatchHistory> findByUserIdOrderByLastWatchedAtDesc(Long userId);

    @Query("SELECT wh FROM WatchHistory wh JOIN FETCH wh.video WHERE wh.user.id = :userId ORDER BY wh.lastWatchedAt DESC")
    List<WatchHistory> findContinueWatchingByUserId(@Param("userId") Long userId);

    Optional<WatchHistory> findByUser_IdAndVideo_Id(Long userId, Long videoId);
}