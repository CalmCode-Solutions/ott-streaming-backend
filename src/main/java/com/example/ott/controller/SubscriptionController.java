package com.example.ott.controller;

import com.example.ott.dto.request.SubscribeRequest;
import com.example.ott.dto.response.SubscriptionPlanResponse;
import com.example.ott.dto.response.SubscriptionResponse;
import com.example.ott.dto.response.SubscriptionStatusResponse;
import com.example.ott.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Subscriptions & Plans", description = "Endpoints for subscription plans and user subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @GetMapping("/api/plans")
    @Operation(summary = "Display available subscription plans/packages")
    public List<SubscriptionPlanResponse> getPlans() {
        return subscriptionService.getActivePlans();
    }

    @PostMapping("/api/subscriptions")
    @Operation(summary = "Allow logged-in user to subscribe to a plan")
    public ResponseEntity<SubscriptionResponse> subscribe(
            Authentication authentication,
            @Valid @RequestBody SubscribeRequest request) {
        SubscriptionResponse response = subscriptionService.subscribe(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/subscriptions/status")
    @Operation(summary = "Check whether the currently logged-in user has an active subscription")
    public SubscriptionStatusResponse checkStatus(Authentication authentication) {
        return subscriptionService.checkSubscriptionStatus(authentication.getName());
    }

    @GetMapping("/api/subscriptions/my")
    @Operation(summary = "Retrieve current user's subscription history")
    public List<SubscriptionResponse> getMySubscriptions(Authentication authentication) {
        return subscriptionService.getUserSubscriptions(authentication.getName());
    }
}
