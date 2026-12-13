package com.example.ott.service.impl;

import com.example.ott.dto.response.ChannelResponse;
import com.example.ott.dto.response.StreamTokenResponse;
import com.example.ott.dto.response.VideoResponse;
import com.example.ott.entity.Video;
import com.example.ott.entity.VideoType;
import com.example.ott.exception.ResourceNotFoundException;
import com.example.ott.repository.ChannelRepository;
import com.example.ott.repository.VideoRepository;
import com.example.ott.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CatalogServiceImpl implements CatalogService {

    private final VideoRepository videoRepository;
    private final ChannelRepository channelRepository;

    @Override
    @Transactional(readOnly = true)
    public List<VideoResponse> getVideos(VideoType type, String query) {
        String normalizedQuery = (query == null) ? "" : query.trim();
        return videoRepository.searchVideos(type, normalizedQuery, Pageable.unpaged())
                .getContent()
                .stream()
                .map(VideoResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VideoResponse getVideoById(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        return VideoResponse.from(video);
    }

    @Override
    @Transactional(readOnly = true)
    public StreamTokenResponse generateStreamToken(Long videoId, String userEmail) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));

        Instant expiresAt = Instant.now().plus(30, ChronoUnit.MINUTES);
        String rawPayload = video.getId() + ":" + userEmail + ":" + expiresAt.toEpochMilli() + ":" + UUID.randomUUID();
        String token = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(rawPayload.getBytes(StandardCharsets.UTF_8));

        return new StreamTokenResponse(
                video.getId(),
                video.getVideoUrl(),
                token,
                expiresAt
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChannelResponse> getActiveChannels() {
        return channelRepository.findByIsActiveTrueOrderByIdAsc()
                .stream()
                .map(ChannelResponse::from)
                .toList();
    }
}