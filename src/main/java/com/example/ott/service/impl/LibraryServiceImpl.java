package com.example.ott.service.impl;

import com.example.ott.dto.ContinueWatchingResponse;
import com.example.ott.dto.FavoriteVideoResponse;
import com.example.ott.dto.ProgressRequest;
import com.example.ott.entity.User;
import com.example.ott.entity.UserFavorite;
import com.example.ott.entity.Video;
import com.example.ott.entity.WatchHistory;
import com.example.ott.exception.ResourceNotFoundException;
import com.example.ott.repository.UserFavoriteRepository;
import com.example.ott.repository.UserRepository;
import com.example.ott.repository.VideoRepository;
import com.example.ott.repository.WatchHistoryRepository;
import com.example.ott.service.LibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LibraryServiceImpl implements LibraryService {

    private final UserRepository userRepository;
    private final VideoRepository videoRepository;
    private final UserFavoriteRepository userFavoriteRepository;
    private final WatchHistoryRepository watchHistoryRepository;

    public LibraryServiceImpl(UserRepository userRepository, VideoRepository videoRepository, UserFavoriteRepository userFavoriteRepository, WatchHistoryRepository watchHistoryRepository) {
        this.userRepository = userRepository;
        this.videoRepository = videoRepository;
        this.userFavoriteRepository = userFavoriteRepository;
        this.watchHistoryRepository = watchHistoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FavoriteVideoResponse> getFavorites(String userEmail) {
        User user = findUserByEmail(userEmail);
        return userFavoriteRepository.findAllByUserIdWithVideo(user.getId())
                .stream()
                .map(fav -> toFavoriteResponse(fav.getVideo()))
                .toList();
    }

    @Override
    @Transactional
    public List<FavoriteVideoResponse> addFavorite(String userEmail, Long videoId) {
        User user = findUserByEmail(userEmail);
        Video video = findVideoById(videoId);

        if (!userFavoriteRepository.existsByUser_IdAndVideo_Id(user.getId(), video.getId())) {
            UserFavorite favorite = UserFavorite.builder()
                    .user(user)
                    .video(video)
                    .build();
            userFavoriteRepository.save(favorite);
        }

        return getFavorites(userEmail);
    }

    @Override
    @Transactional
    public List<FavoriteVideoResponse> removeFavorite(String userEmail, Long videoId) {
        User user = findUserByEmail(userEmail);
        Video video = findVideoById(videoId);

        int deleted = userFavoriteRepository.deleteByUserIdAndVideoId(user.getId(), (Long) video.getId());
        if (deleted == 0) {
            throw new ResourceNotFoundException("Favorite not found for video id: " + video.getId());
        }

        return getFavorites(userEmail);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContinueWatchingResponse> getContinueWatching(String userEmail) {
        User user = findUserByEmail(userEmail);
        return watchHistoryRepository.findContinueWatchingByUserId(user.getId())
                .stream()
                .map(this::toContinueWatchingResponse)
                .toList();
    }

    @Override
    @Transactional
    public ContinueWatchingResponse saveProgress(String userEmail, ProgressRequest request) {
        User user = findUserByEmail(userEmail);
        Video video = findVideoById(request.getVideoId());

        int rawDuration = request.getDurationSeconds() != null ? request.getDurationSeconds() : 0;
        int duration = rawDuration > 0
                ? rawDuration
                : (video.getDurationMinutes() != null ? video.getDurationMinutes() * 60 : 0);

        int rawProgress = request.getProgressSeconds() != null ? Math.max(0, request.getProgressSeconds()) : 0;
        int progress = duration > 0 ? Math.min(rawProgress, duration) : rawProgress;

        WatchHistory history = watchHistoryRepository
                .findByUser_IdAndVideo_Id(user.getId(), video.getId())
                .orElseGet(() -> WatchHistory.builder()
                        .user(user)
                        .video(video)
                        .build());

        history.setProgressSeconds(progress);
        history.setDurationSeconds(duration);
        history.setLastWatchedAt(Instant.now());

        WatchHistory saved = watchHistoryRepository.save(history);
        return toContinueWatchingResponse(saved);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private Video findVideoById(Long videoId) {
        return videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));
    }

    private FavoriteVideoResponse toFavoriteResponse(Video video) {
        return FavoriteVideoResponse.builder()
                .id(video.getId())
                .title(video.getTitle())
                .type(video.getType())
                .genre(video.getGenre())
                .posterUrl(video.getPosterUrl())
                .durationMinutes(video.getDurationMinutes())
                .build();
    }

    private ContinueWatchingResponse toContinueWatchingResponse(WatchHistory history) {
        Video video = history.getVideo();
        return ContinueWatchingResponse.builder()
                .videoId(video.getId())
                .title(video.getTitle())
                .type(video.getType())
                .posterUrl(video.getPosterUrl())
                .progressSeconds(history.getProgressSeconds())
                .durationSeconds(history.getDurationSeconds())
                .lastWatchedAt(history.getLastWatchedAt())
                .build();
    }
}