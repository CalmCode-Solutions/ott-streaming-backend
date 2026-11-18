package com.example.ott.repository;

import com.example.ott.entity.Video;
import com.example.ott.entity.VideoType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VideoRepository extends JpaRepository<Video, Long> {

    Page<Video> findByType(VideoType type, Pageable pageable);

    @Query("SELECT v FROM Video v WHERE " +
           "(:type IS NULL OR v.type = :type) AND " +
           "(:query IS NULL OR LOWER(v.title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(v.genre) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Video> searchVideos(@Param("type") VideoType type, @Param("query") String query, Pageable pageable);
}
