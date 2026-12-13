package com.example.ott.controller;

import com.example.ott.dto.ContinueWatchingResponse;
import com.example.ott.dto.FavoriteVideoResponse;
import com.example.ott.dto.ProgressRequest;
import com.example.ott.service.LibraryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/library")
@RequiredArgsConstructor
public class LibraryController {

    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    private String extractUserEmail(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        return authentication.getName();
    }

    @PostMapping("/favorites/{id}")
    public ResponseEntity<List<FavoriteVideoResponse>> addFavorite(
            @PathVariable("id") Long videoId,
            Authentication authentication) {
        String email = extractUserEmail(authentication);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(libraryService.addFavorite(email, videoId));
    }

    @DeleteMapping("/favorites/{id}")
    public ResponseEntity<List<FavoriteVideoResponse>> removeFavorite(
            @PathVariable("id") Long videoId,
            Authentication authentication) {
        String email = extractUserEmail(authentication);
        return ResponseEntity.ok(libraryService.removeFavorite(email, videoId));
    }

    @GetMapping("/continue-watching")
    public ResponseEntity<List<ContinueWatchingResponse>> getContinueWatching(
            Authentication authentication) {
        String email = extractUserEmail(authentication);
        return ResponseEntity.ok(libraryService.getContinueWatching(email));
    }

    @PostMapping("/progress")
    public ResponseEntity<ContinueWatchingResponse> saveProgress(
            @Valid @RequestBody ProgressRequest request,
            Authentication authentication) {
        String email = extractUserEmail(authentication);
        return ResponseEntity.ok(libraryService.saveProgress(email, request));
    }
}
