package com.example.ott.service;

import com.example.ott.dto.ContinueWatchingResponse;
import com.example.ott.dto.FavoriteVideoResponse;
import com.example.ott.dto.ProgressRequest;

import java.util.List;

public interface LibraryService {

    List<FavoriteVideoResponse> getFavorites(String userEmail);

    List<FavoriteVideoResponse> addFavorite(String userEmail, Long videoId);

    List<FavoriteVideoResponse> removeFavorite(String userEmail, Long videoId);

    List<ContinueWatchingResponse> getContinueWatching(String userEmail);

    ContinueWatchingResponse saveProgress(String userEmail, ProgressRequest request);
}