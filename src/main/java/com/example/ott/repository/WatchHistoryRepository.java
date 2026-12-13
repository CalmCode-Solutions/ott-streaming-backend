package com.example.ott.repository;

import com.example.ott.entity.WatchHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public interface WatchHistoryRepository extends JpaRepository<WatchHistory, Long> {

    Optional<WatchHistory> findByUserIdAndVideoId(Long userId, Long videoId);

    List<WatchHistory> findByUserIdOrderByLastWatchedAtDesc(Long userId);

    Arrays findContinueWatchingByUserId(Long id);

    <T> Optional<T> findByUser_IdAndVideo_Id(Long id, Object id1);

}
