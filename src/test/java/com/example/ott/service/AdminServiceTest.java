package com.example.ott.service;

import com.example.ott.dto.request.ChannelRequest;
import com.example.ott.dto.request.SubscriptionPlanRequest;
import com.example.ott.dto.request.VideoRequest;
import com.example.ott.dto.response.AdminStatsResponse;
import com.example.ott.dto.response.ChannelResponse;
import com.example.ott.dto.response.SubscriptionPlanResponse;
import com.example.ott.dto.response.VideoResponse;
import com.example.ott.entity.*;
import com.example.ott.exception.ResourceNotFoundException;
import com.example.ott.repository.*;
import com.example.ott.service.impl.AdminServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private VideoRepository videoRepository;

    @Mock
    private ChannelRepository channelRepository;

    @Mock
    private SubscriptionPlanRepository subscriptionPlanRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminServiceImpl adminService;

    private Video testVideo;
    private Channel testChannel;

    @BeforeEach
    void setUp() {
        testVideo = Video.builder()
                .id(1L)
                .title("Inception")
                .description("A mind-bending thriller")
                .type(VideoType.MOVIE)
                .genre("Sci-Fi")
                .posterUrl("http://example.com/poster.jpg")
                .videoUrl("http://example.com/video.mp4")
                .releaseYear(2010)
                .durationMinutes(148)
                .createdAt(Instant.now())
                .build();

        testChannel = Channel.builder()
                .id(1L)
                .name("CNN")
                .category("News")
                .streamUrl("http://example.com/stream.m3u8")
                .logoUrl("http://example.com/cnn.png")
                .isActive(true)
                .build();
    }

    @Test
    void createVideo_SavesAndReturnsVideoResponse() {
        VideoRequest request = new VideoRequest(
                "Inception", "A mind-bending thriller", VideoType.MOVIE, "Sci-Fi",
                "http://example.com/poster.jpg", "http://example.com/video.mp4", 2010, 148
        );

        when(videoRepository.save(any(Video.class))).thenAnswer(inv -> {
            Video v = inv.getArgument(0);
            v.setId(1L);
            return v;
        });

        VideoResponse response = adminService.createVideo(request);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("Inception");
    }

    @Test
    void getVideoById_WhenFound_ReturnsResponse() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(testVideo));

        VideoResponse response = adminService.getVideoById(1L);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(1L);
    }

    @Test
    void getVideoById_WhenNotFound_ThrowsException() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.getVideoById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateVideo_UpdatesFieldsAndSaves() {
        VideoRequest updateRequest = new VideoRequest(
                "Inception Remastered", "Updated description", VideoType.MOVIE, "Sci-Fi",
                "http://example.com/new.jpg", "http://example.com/new.mp4", 2010, 150
        );

        when(videoRepository.findById(1L)).thenReturn(Optional.of(testVideo));
        when(videoRepository.save(any(Video.class))).thenAnswer(inv -> inv.getArgument(0));

        VideoResponse response = adminService.updateVideo(1L, updateRequest);

        assertThat(response.title()).isEqualTo("Inception Remastered");
        assertThat(response.durationMinutes()).isEqualTo(150);
    }

    @Test
    void deleteVideo_DeletesFromRepository() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(testVideo));

        adminService.deleteVideo(1L);

        verify(videoRepository).delete(testVideo);
    }

    @Test
    void createChannel_SavesAndReturnsChannelResponse() {
        ChannelRequest request = new ChannelRequest("BBC", "News", "http://example.com/bbc.m3u8", "http://example.com/bbc.png", true);

        when(channelRepository.save(any(Channel.class))).thenAnswer(inv -> {
            Channel c = inv.getArgument(0);
            c.setId(2L);
            return c;
        });

        ChannelResponse response = adminService.createChannel(request);

        assertThat(response.id()).isEqualTo(2L);
        assertThat(response.name()).isEqualTo("BBC");
    }

    @Test
    void getStats_AggregatesCountsCorrectly() {
        when(userRepository.count()).thenReturn(100L);
        when(subscriptionRepository.countByStatusAndEndDateAfter(eq(SubscriptionStatus.ACTIVE), any(Instant.class))).thenReturn(45L);
        when(videoRepository.count()).thenReturn(150L);
        when(channelRepository.count()).thenReturn(20L);

        AdminStatsResponse stats = adminService.getStats();

        assertThat(stats.totalUsers()).isEqualTo(100L);
        assertThat(stats.activeSubscriptions()).isEqualTo(45L);
        assertThat(stats.totalVideos()).isEqualTo(150L);
        assertThat(stats.totalChannels()).isEqualTo(20L);
    }
}
