package com.example.ott.controller;

import com.example.ott.dto.response.StreamTokenResponse;
import com.example.ott.dto.response.VideoResponse;
import com.example.ott.entity.VideoType;
import com.example.ott.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {

    private final CatalogService catalogService;

    @GetMapping
    public ResponseEntity<List<VideoResponse>> getVideos(
            @RequestParam(name = "type", required = false) VideoType type,
            @RequestParam(name = "q", required = false) String query
    ) {
        return ResponseEntity.ok(catalogService.getVideos(type, query));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VideoResponse> getVideoById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(catalogService.getVideoById(id));
    }

    @GetMapping("/{id}/stream-token")
    public ResponseEntity<StreamTokenResponse> getStreamToken(
            @PathVariable("id") Long id,
            Authentication authentication
    ) {
        String userEmail = (authentication != null) ? authentication.getName() : "anonymous";
        return ResponseEntity.ok(catalogService.generateStreamToken(id, userEmail));
    }
}