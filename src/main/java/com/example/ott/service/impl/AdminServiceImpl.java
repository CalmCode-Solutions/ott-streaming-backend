package com.example.ott.service.impl;

import com.example.ott.dto.request.ChannelRequest;
import com.example.ott.dto.request.SubscriptionPlanRequest;
import com.example.ott.dto.request.VideoRequest;
import com.example.ott.dto.response.AdminStatsResponse;
import com.example.ott.dto.response.ChannelResponse;
import com.example.ott.dto.response.SubscriptionPlanResponse;
import com.example.ott.dto.response.VideoResponse;
import com.example.ott.entity.Channel;
import com.example.ott.entity.SubscriptionPlan;
import com.example.ott.entity.SubscriptionStatus;
import com.example.ott.entity.Video;
import com.example.ott.exception.ResourceNotFoundException;
import com.example.ott.repository.ChannelRepository;
import com.example.ott.repository.SubscriptionPlanRepository;
import com.example.ott.repository.SubscriptionRepository;
import com.example.ott.repository.UserRepository;
import com.example.ott.repository.VideoRepository;
import com.example.ott.service.AdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final VideoRepository videoRepository;
    private final ChannelRepository channelRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    // ==========================================================
    // Video CRUD
    // ==========================================================

    @Override
    @Transactional
    public VideoResponse createVideo(VideoRequest request) {
        Video video = Video.builder()
                .title(request.title())
                .description(request.description())
                .type(request.type())
                .genre(request.genre())
                .posterUrl(request.posterUrl())
                .videoUrl(request.videoUrl())
                .releaseYear(request.releaseYear())
                .durationMinutes(request.durationMinutes())
                .build();

        Video saved = videoRepository.save(video);
        log.info("Admin created video [id={}, title={}]", saved.getId(), saved.getTitle());
        return VideoResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VideoResponse> getAllVideos(Pageable pageable) {
        return videoRepository.findAll(pageable).map(VideoResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public VideoResponse getVideoById(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        return VideoResponse.from(video);
    }

    @Override
    @Transactional
    public VideoResponse updateVideo(Long id, VideoRequest request) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));

        video.setTitle(request.title());
        video.setDescription(request.description());
        video.setType(request.type());
        video.setGenre(request.genre());
        video.setPosterUrl(request.posterUrl());
        video.setVideoUrl(request.videoUrl());
        video.setReleaseYear(request.releaseYear());
        video.setDurationMinutes(request.durationMinutes());

        Video updated = videoRepository.save(video);
        log.info("Admin updated video [id={}, title={}]", updated.getId(), updated.getTitle());
        return VideoResponse.from(updated);
    }

    @Override
    @Transactional
    public void deleteVideo(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        videoRepository.delete(video);
        log.info("Admin deleted video [id={}]", id);
    }

    // ==========================================================
    // Channel CRUD
    // ==========================================================

    @Override
    @Transactional
    public ChannelResponse createChannel(ChannelRequest request) {
        Channel channel = Channel.builder()
                .name(request.name())
                .category(request.category())
                .streamUrl(request.streamUrl())
                .logoUrl(request.logoUrl())
                .isActive(request.isActive() != null ? request.isActive() : true)
                .build();

        Channel saved = channelRepository.save(channel);
        log.info("Admin created channel [id={}, name={}]", saved.getId(), saved.getName());
        return ChannelResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ChannelResponse> getAllChannels(Pageable pageable) {
        return channelRepository.findAll(pageable).map(ChannelResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public ChannelResponse getChannelById(Long id) {
        Channel channel = channelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Channel not found with id: " + id));
        return ChannelResponse.from(channel);
    }

    @Override
    @Transactional
    public ChannelResponse updateChannel(Long id, ChannelRequest request) {
        Channel channel = channelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Channel not found with id: " + id));

        channel.setName(request.name());
        channel.setCategory(request.category());
        channel.setStreamUrl(request.streamUrl());
        channel.setLogoUrl(request.logoUrl());
        if (request.isActive() != null) {
            channel.setIsActive(request.isActive());
        }

        Channel updated = channelRepository.save(channel);
        log.info("Admin updated channel [id={}, name={}]", updated.getId(), updated.getName());
        return ChannelResponse.from(updated);
    }

    @Override
    @Transactional
    public void deleteChannel(Long id) {
        Channel channel = channelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Channel not found with id: " + id));
        channelRepository.delete(channel);
        log.info("Admin deleted channel [id={}]", id);
    }

    // ==========================================================
    // Subscription Plan CRUD
    // ==========================================================

    @Override
    @Transactional
    public SubscriptionPlanResponse createPlan(SubscriptionPlanRequest request) {
        SubscriptionPlan plan = SubscriptionPlan.builder()
                .name(request.name())
                .price(request.price())
                .resolution(request.resolution())
                .maxScreens(request.maxScreens() != null ? request.maxScreens() : 1)
                .isActive(request.isActive() != null ? request.isActive() : true)
                .build();

        SubscriptionPlan saved = subscriptionPlanRepository.save(plan);
        log.info("Admin created subscription plan [id={}, name={}]", saved.getId(), saved.getName());
        return SubscriptionPlanResponse.from(saved);
    }

    @Override
    @Transactional
    public SubscriptionPlanResponse updatePlan(Long id, SubscriptionPlanRequest request) {
        SubscriptionPlan plan = subscriptionPlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found with id: " + id));

        plan.setName(request.name());
        plan.setPrice(request.price());
        plan.setResolution(request.resolution());
        if (request.maxScreens() != null) {
            plan.setMaxScreens(request.maxScreens());
        }
        if (request.isActive() != null) {
            plan.setIsActive(request.isActive());
        }

        SubscriptionPlan updated = subscriptionPlanRepository.save(plan);
        log.info("Admin updated subscription plan [id={}, name={}]", updated.getId(), updated.getName());
        return SubscriptionPlanResponse.from(updated);
    }

    @Override
    @Transactional
    public void deletePlan(Long id) {
        SubscriptionPlan plan = subscriptionPlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found with id: " + id));
        // Soft delete / deactivate rather than breaking FK relations
        plan.setIsActive(false);
        subscriptionPlanRepository.save(plan);
        log.info("Admin deactivated subscription plan [id={}]", id);
    }

    // ==========================================================
    // Admin Overview Stats
    // ==========================================================

    @Override
    @Transactional(readOnly = true)
    public AdminStatsResponse getStats() {
        long totalUsers = userRepository.count();
        long activeSubs = subscriptionRepository.countByStatusAndEndDateAfter(SubscriptionStatus.ACTIVE, Instant.now());
        long totalVideos = videoRepository.count();
        long totalChannels = channelRepository.count();

        return new AdminStatsResponse(totalUsers, activeSubs, totalVideos, totalChannels);
    }
}
