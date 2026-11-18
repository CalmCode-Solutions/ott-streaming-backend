package com.example.ott.service;

import com.example.ott.dto.request.ChannelRequest;
import com.example.ott.dto.request.SubscriptionPlanRequest;
import com.example.ott.dto.request.VideoRequest;
import com.example.ott.dto.response.AdminStatsResponse;
import com.example.ott.dto.response.ChannelResponse;
import com.example.ott.dto.response.SubscriptionPlanResponse;
import com.example.ott.dto.response.VideoResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdminService {

    // Video CRUD
    VideoResponse createVideo(VideoRequest request);

    Page<VideoResponse> getAllVideos(Pageable pageable);

    VideoResponse getVideoById(Long id);

    VideoResponse updateVideo(Long id, VideoRequest request);

    void deleteVideo(Long id);

    // Channel CRUD
    ChannelResponse createChannel(ChannelRequest request);

    Page<ChannelResponse> getAllChannels(Pageable pageable);

    ChannelResponse getChannelById(Long id);

    ChannelResponse updateChannel(Long id, ChannelRequest request);

    void deleteChannel(Long id);

    // Plan CRUD
    SubscriptionPlanResponse createPlan(SubscriptionPlanRequest request);

    SubscriptionPlanResponse updatePlan(Long id, SubscriptionPlanRequest request);

    void deletePlan(Long id);

    // Overview Stats
    AdminStatsResponse getStats();
}
