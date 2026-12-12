package com.example.ott.controller;

import com.example.ott.dto.request.ChannelRequest;
import com.example.ott.dto.request.SubscriptionPlanRequest;
import com.example.ott.dto.request.VideoRequest;
import com.example.ott.dto.response.AdminStatsResponse;
import com.example.ott.dto.response.ChannelResponse;
import com.example.ott.dto.response.SubscriptionPlanResponse;
import com.example.ott.dto.response.VideoResponse;
import com.example.ott.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Portal", description = "Administrative management for videos, channels, and platform analytics")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final AdminService adminService;

    // ==========================================================
    // Videos Management
    // ==========================================================

    @PostMapping("/videos")
    @Operation(summary = "Add a new video (Movie, Series, Documentary)")
    public ResponseEntity<VideoResponse> createVideo(@Valid @RequestBody VideoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createVideo(request));
    }

    @GetMapping("/videos")
    @Operation(summary = "Get paginated list of all videos")
    public Page<VideoResponse> getAllVideos(Pageable pageable) {
        return adminService.getAllVideos(pageable);
    }

    @GetMapping("/videos/{id}")
    @Operation(summary = "Get video details by ID")
    public VideoResponse getVideoById(@PathVariable Long id) {
        return adminService.getVideoById(id);
    }

    @PutMapping("/videos/{id}")
    @Operation(summary = "Update an existing video by ID")
    public VideoResponse updateVideo(@PathVariable Long id, @Valid @RequestBody VideoRequest request) {
        return adminService.updateVideo(id, request);
    }

    @DeleteMapping("/videos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a video by ID")
    public void deleteVideo(@PathVariable Long id) {
        adminService.deleteVideo(id);
    }

    // ==========================================================
    // Channels Management
    // ==========================================================

    @PostMapping("/channels")
    @Operation(summary = "Add a new live TV channel")
    public ResponseEntity<ChannelResponse> createChannel(@Valid @RequestBody ChannelRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createChannel(request));
    }

    @GetMapping("/channels")
    @Operation(summary = "Get paginated list of all channels")
    public Page<ChannelResponse> getAllChannels(Pageable pageable) {
        return adminService.getAllChannels(pageable);
    }

    @GetMapping("/channels/{id}")
    @Operation(summary = "Get live TV channel details by ID")
    public ChannelResponse getChannelById(@PathVariable Long id) {
        return adminService.getChannelById(id);
    }

    @PutMapping("/channels/{id}")
    @Operation(summary = "Update an existing channel by ID")
    public ChannelResponse updateChannel(@PathVariable Long id, @Valid @RequestBody ChannelRequest request) {
        return adminService.updateChannel(id, request);
    }

    @DeleteMapping("/channels/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a channel by ID")
    public void deleteChannel(@PathVariable Long id) {
        adminService.deleteChannel(id);
    }

    // ==========================================================
    // Subscription Plans Management
    // ==========================================================

    @PostMapping("/plans")
    @Operation(summary = "Create a new subscription plan")
    public ResponseEntity<SubscriptionPlanResponse> createPlan(@Valid @RequestBody SubscriptionPlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createPlan(request));
    }

    @PutMapping("/plans/{id}")
    @Operation(summary = "Update a subscription plan by ID")
    public SubscriptionPlanResponse updatePlan(@PathVariable Long id, @Valid @RequestBody SubscriptionPlanRequest request) {
        return adminService.updatePlan(id, request);
    }

    @DeleteMapping("/plans/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Deactivate a subscription plan by ID")
    public void deletePlan(@PathVariable Long id) {
        adminService.deletePlan(id);
    }

    // ==========================================================
    // Platform Stats Overview
    // ==========================================================

    @GetMapping("/stats")
    @Operation(summary = "Get platform overview statistics (users, active subscriptions, content counts)")
    public AdminStatsResponse getStats() {
        return adminService.getStats();
    }
}
