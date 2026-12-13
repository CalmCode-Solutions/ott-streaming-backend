package com.example.ott.service;

import com.example.ott.dto.request.SubscribeRequest;
import com.example.ott.dto.response.SubscriptionPlanResponse;
import com.example.ott.dto.response.SubscriptionResponse;
import com.example.ott.dto.response.SubscriptionStatusResponse;

import java.util.List;

public interface SubscriptionService {

    List<SubscriptionPlanResponse> getActivePlans();

    SubscriptionResponse subscribe(String userEmail, SubscribeRequest request);

    SubscriptionStatusResponse checkSubscriptionStatus(String userEmail);

    boolean hasActiveSubscription(Long userId);

    boolean hasActiveSubscription(String userEmail);

    List<SubscriptionResponse> getUserSubscriptions(String userEmail);
}
