package com.example.ott.repository;

import com.example.ott.entity.UserFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserFavoriteRepository extends JpaRepository<UserFavorite, UserFavorite.UserFavoriteId> {

    boolean existsByUser_IdAndVideo_Id(Long userId, Long videoId);

    @Query("SELECT uf FROM UserFavorite uf JOIN FETCH uf.video WHERE uf.user.id = :userId")
    List<UserFavorite> findAllByUserIdWithVideo(@Param("userId") Long userId);

    @Modifying
    @Query("DELETE FROM UserFavorite uf WHERE uf.user.id = :userId AND uf.video.id = :videoId")
    int deleteByUserIdAndVideoId(@Param("userId") Long userId, @Param("videoId") Long videoId);
}
