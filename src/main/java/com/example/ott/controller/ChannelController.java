package com.example.ott.controller;

import com.example.ott.dto.response.ChannelResponse;
import com.example.ott.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/channels")
@RequiredArgsConstructor
public class ChannelController {

    private final CatalogService catalogService;

    @GetMapping
    public ResponseEntity<List<ChannelResponse>> getChannels() {
        return ResponseEntity.ok(catalogService.getActiveChannels());
    }
}