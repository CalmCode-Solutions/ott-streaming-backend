package com.example.ott.controller;

import com.example.ott.config.JwtProperties;
import com.example.ott.dto.request.ChannelRequest;
import com.example.ott.dto.request.VideoRequest;
import com.example.ott.dto.response.AdminStatsResponse;
import com.example.ott.dto.response.ChannelResponse;
import com.example.ott.dto.response.VideoResponse;
import com.example.ott.entity.VideoType;
import com.example.ott.security.CustomUserDetailsService;
import com.example.ott.security.JwtService;
import com.example.ott.security.SecurityConfig;
import com.example.ott.service.AdminService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminController.class)
@Import(SecurityConfig.class)
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AdminService adminService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService userDetailsService;

    @MockBean
    private JwtProperties jwtProperties;

    @Test
    void whenUnauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/admin/videos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = "USER")
    void whenUserRole_AccessAdminVideos_ReturnsForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/videos"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void whenAdminRole_GetAllVideos_ReturnsOk() throws Exception {
        when(adminService.getAllVideos(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/api/admin/videos"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void whenAdminRole_CreateVideo_ReturnsCreated() throws Exception {
        VideoRequest request = new VideoRequest(
                "Interstellar", "Space exploration", VideoType.MOVIE, "Sci-Fi",
                "http://example.com/poster.jpg", "http://example.com/video.mp4", 2014, 169
        );
        VideoResponse response = new VideoResponse(
                1L, "Interstellar", "Space exploration", VideoType.MOVIE, "Sci-Fi",
                "http://example.com/poster.jpg", "http://example.com/video.mp4", 2014, 169, Instant.now()
        );

        when(adminService.createVideo(any(VideoRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/admin/videos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Interstellar"));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void whenAdminRole_DeleteVideo_ReturnsNoContent() throws Exception {
        doNothing().when(adminService).deleteVideo(1L);

        mockMvc.perform(delete("/api/admin/videos/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void whenAdminRole_CreateChannel_ReturnsCreated() throws Exception {
        ChannelRequest request = new ChannelRequest("HBO", "Movies", "http://example.com/hbo.m3u8", "http://example.com/hbo.png", true);
        ChannelResponse response = new ChannelResponse(1L, "HBO", "Movies", "http://example.com/hbo.m3u8", "http://example.com/hbo.png", true);

        when(adminService.createChannel(any(ChannelRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/admin/channels")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("HBO"));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void whenAdminRole_GetStats_ReturnsOk() throws Exception {
        when(adminService.getStats()).thenReturn(new AdminStatsResponse(100L, 50L, 200L, 10L));

        mockMvc.perform(get("/api/admin/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").value(100L))
                .andExpect(jsonPath("$.activeSubscriptions").value(50L));
    }
}
