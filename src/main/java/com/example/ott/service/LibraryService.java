package com.example.ott.service;

import com.example.ott.dto.ContinueWatchingResponse;
import com.example.ott.dto.FavoriteVideoResponse;
import com.example.ott.dto.ProgressRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public interface LibraryService {

    List<FavoriteVideoResponse> getFavorites(String userEmail);

    List<FavoriteVideoResponse> addFavorite(String userEmail, Long videoId);

    List<FavoriteVideoResponse> removeFavorite(String userEmail, Long videoId);

    List<ContinueWatchingResponse> getContinueWatching(String userEmail);

    ContinueWatchingResponse saveProgress(String userEmail, ProgressRequest request);
}