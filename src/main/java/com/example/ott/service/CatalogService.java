package com.example.ott.service;

import com.example.ott.dto.response.ChannelResponse;
import com.example.ott.dto.response.StreamTokenResponse;
import com.example.ott.dto.response.VideoResponse;
import com.example.ott.entity.VideoType;

import java.util.List;

public interface CatalogService {

    List<VideoResponse> getVideos(VideoType type, String query);

    VideoResponse getVideoById(Long id);

    StreamTokenResponse generateStreamToken(Long videoId, String userEmail);

    List<ChannelResponse> getActiveChannels();
}