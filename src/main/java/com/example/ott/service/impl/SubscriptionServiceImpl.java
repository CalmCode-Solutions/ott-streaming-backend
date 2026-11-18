package com.example.ott.service.impl;

import com.example.ott.dto.request.SubscribeRequest;
import com.example.ott.dto.response.SubscriptionPlanResponse;
import com.example.ott.dto.response.SubscriptionResponse;
import com.example.ott.dto.response.SubscriptionStatusResponse;
import com.example.ott.entity.Subscription;
import com.example.ott.entity.SubscriptionPlan;
import com.example.ott.entity.SubscriptionStatus;
import com.example.ott.entity.User;
import com.example.ott.exception.BadRequestException;
import com.example.ott.exception.ResourceNotFoundException;
import com.example.ott.repository.SubscriptionPlanRepository;
import com.example.ott.repository.SubscriptionRepository;
import com.example.ott.repository.UserRepository;
import com.example.ott.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl implements SubscriptionService {

    private final UserRepository userRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final SubscriptionRepository subscriptionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionPlanResponse> getActivePlans() {
        return subscriptionPlanRepository.findByIsActiveTrue()
                .stream()
                .map(SubscriptionPlanResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public SubscriptionResponse subscribe(String userEmail, SubscribeRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        SubscriptionPlan plan = subscriptionPlanRepository.findById(request.planId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found"));

        if (!Boolean.TRUE.equals(plan.getIsActive())) {
            throw new BadRequestException("Selected subscription plan is not active");
        }

        Instant now = Instant.now();
        Optional<Subscription> existingActive = subscriptionRepository.findCurrentActive(user.getId(), now);

        Instant startDate = now;
        Instant endDate = now.plus(30, ChronoUnit.DAYS);

        if (existingActive.isPresent()) {
            Subscription current = existingActive.get();
            if (current.getPlan() != null && current.getPlan().getId().equals(plan.getId())) {
                // Extending existing active subscription on the same plan
                startDate = current.getEndDate();
                endDate = current.getEndDate().plus(30, ChronoUnit.DAYS);
                log.info("Extending existing subscription for user: {} on plan: {}", user.getEmail(), plan.getName());
            } else {
                // Switching or upgrading plan: supersede the previous active subscription
                current.setStatus(SubscriptionStatus.CANCELLED);
                subscriptionRepository.save(current);
                log.info("Cancelled previous plan for user: {} to switch to: {}", user.getEmail(), plan.getName());
            }
        }

        Subscription newSubscription = Subscription.builder()
                .user(user)
                .plan(plan)
                .status(SubscriptionStatus.ACTIVE)
                .startDate(startDate)
                .endDate(endDate)
                .build();

        Subscription saved = subscriptionRepository.save(newSubscription);
        log.info("Created subscription [id={}] for user: {}", saved.getId(), user.getEmail());

        return SubscriptionResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SubscriptionStatusResponse checkSubscriptionStatus(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Optional<Subscription> activeSub = subscriptionRepository.findCurrentActive(user.getId(), Instant.now());
        if (activeSub.isPresent()) {
            return SubscriptionStatusResponse.active(SubscriptionResponse.from(activeSub.get()));
        } else {
            return SubscriptionStatusResponse.inactive("No active subscription found");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasActiveSubscription(Long userId) {
        if (userId == null) {
            return false;
        }
        return subscriptionRepository.existsByUserIdAndStatusAndEndDateAfter(userId, SubscriptionStatus.ACTIVE, Instant.now());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasActiveSubscription(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .map(user -> hasActiveSubscription(user.getId()))
                .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getUserSubscriptions(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return subscriptionRepository.findByUserIdOrderByStartDateDesc(user.getId())
                .stream()
                .map(SubscriptionResponse::from)
                .toList();
    }
}
