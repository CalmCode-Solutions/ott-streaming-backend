package com.example.ott.service;

import com.example.ott.dto.request.SubscribeRequest;
import com.example.ott.dto.response.SubscriptionPlanResponse;
import com.example.ott.dto.response.SubscriptionResponse;
import com.example.ott.dto.response.SubscriptionStatusResponse;
import com.example.ott.entity.Role;
import com.example.ott.entity.Subscription;
import com.example.ott.entity.SubscriptionPlan;
import com.example.ott.entity.SubscriptionStatus;
import com.example.ott.entity.User;
import com.example.ott.exception.BadRequestException;
import com.example.ott.exception.ResourceNotFoundException;
import com.example.ott.repository.SubscriptionPlanRepository;
import com.example.ott.repository.SubscriptionRepository;
import com.example.ott.repository.UserRepository;
import com.example.ott.service.impl.SubscriptionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SubscriptionPlanRepository subscriptionPlanRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @InjectMocks
    private SubscriptionServiceImpl subscriptionService;

    private User testUser;
    private SubscriptionPlan testPlan;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("user@example.com")
                .fullName("Test User")
                .role(Role.USER)
                .enabled(true)
                .build();

        testPlan = SubscriptionPlan.builder()
                .id(1L)
                .name("Standard")
                .price(new BigDecimal("14.99"))
                .resolution("1080p")
                .maxScreens(2)
                .isActive(true)
                .build();
    }

    @Test
    void getActivePlans_ReturnsOnlyActivePlans() {
        when(subscriptionPlanRepository.findByIsActiveTrue()).thenReturn(List.of(testPlan));

        List<SubscriptionPlanResponse> plans = subscriptionService.getActivePlans();

        assertThat(plans).hasSize(1);
        assertThat(plans.get(0).name()).isEqualTo("Standard");
    }

    @Test
    void subscribe_WhenNoActiveSubscription_CreatesNew() {
        SubscribeRequest request = new SubscribeRequest(1L);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(testUser));
        when(subscriptionPlanRepository.findById(1L)).thenReturn(Optional.of(testPlan));
        when(subscriptionRepository.findActiveSubscriptions(eq(1L), eq(SubscriptionStatus.ACTIVE), any(Instant.class)))
                .thenReturn(List.of());
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> {
            Subscription s = invocation.getArgument(0);
            s.setId(10L);
            return s;
        });

        SubscriptionResponse response = subscriptionService.subscribe("user@example.com", request);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.status()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(response.plan().name()).isEqualTo("Standard");
        verify(subscriptionRepository).save(any(Subscription.class));
    }

    @Test
    void subscribe_WhenActiveSubscriptionSamePlan_ExtendsEndDate() {
        SubscribeRequest request = new SubscribeRequest(1L);
        Instant futureEnd = Instant.now().plus(10, ChronoUnit.DAYS);

        Subscription activeSub = Subscription.builder()
                .id(5L)
                .user(testUser)
                .plan(testPlan)
                .status(SubscriptionStatus.ACTIVE)
                .startDate(Instant.now().minus(20, ChronoUnit.DAYS))
                .endDate(futureEnd)
                .build();

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(testUser));
        when(subscriptionPlanRepository.findById(1L)).thenReturn(Optional.of(testPlan));
        when(subscriptionRepository.findActiveSubscriptions(eq(1L), eq(SubscriptionStatus.ACTIVE), any(Instant.class)))
                .thenReturn(List.of(activeSub));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> {
            Subscription s = invocation.getArgument(0);
            s.setId(11L);
            return s;
        });

        SubscriptionResponse response = subscriptionService.subscribe("user@example.com", request);

        assertThat(response).isNotNull();
        assertThat(response.startDate()).isEqualTo(futureEnd);
        verify(subscriptionRepository).save(any(Subscription.class));
    }

    @Test
    void subscribe_WhenActiveSubscriptionDifferentPlan_CancelsOldPlan() {
        SubscribeRequest request = new SubscribeRequest(2L);
        SubscriptionPlan premiumPlan = SubscriptionPlan.builder()
                .id(2L)
                .name("Premium")
                .price(new BigDecimal("19.99"))
                .resolution("4K")
                .maxScreens(4)
                .isActive(true)
                .build();

        Subscription activeSub = Subscription.builder()
                .id(5L)
                .user(testUser)
                .plan(testPlan) // Standard plan
                .status(SubscriptionStatus.ACTIVE)
                .startDate(Instant.now().minus(10, ChronoUnit.DAYS))
                .endDate(Instant.now().plus(20, ChronoUnit.DAYS))
                .build();

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(testUser));
        when(subscriptionPlanRepository.findById(2L)).thenReturn(Optional.of(premiumPlan));
        when(subscriptionRepository.findActiveSubscriptions(eq(1L), eq(SubscriptionStatus.ACTIVE), any(Instant.class)))
                .thenReturn(List.of(activeSub));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> {
            Subscription s = invocation.getArgument(0);
            if (s.getId() == null) {
                s.setId(12L);
            }
            return s;
        });

        SubscriptionResponse response = subscriptionService.subscribe("user@example.com", request);

        assertThat(response).isNotNull();
        assertThat(activeSub.getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);
        verify(subscriptionRepository).save(activeSub);
        verify(subscriptionRepository, times(2)).save(any(Subscription.class));
    }

    @Test
    void subscribe_WhenPlanInactive_ThrowsBadRequestException() {
        testPlan.setIsActive(false);
        SubscribeRequest request = new SubscribeRequest(1L);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(testUser));
        when(subscriptionPlanRepository.findById(1L)).thenReturn(Optional.of(testPlan));

        assertThatThrownBy(() -> subscriptionService.subscribe("user@example.com", request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("not active");
    }

    @Test
    void checkSubscriptionStatus_WhenActive_ReturnsActiveResponse() {
        Subscription activeSub = Subscription.builder()
                .id(5L)
                .user(testUser)
                .plan(testPlan)
                .status(SubscriptionStatus.ACTIVE)
                .startDate(Instant.now().minus(5, ChronoUnit.DAYS))
                .endDate(Instant.now().plus(25, ChronoUnit.DAYS))
                .build();

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(testUser));
        when(subscriptionRepository.findActiveSubscriptions(eq(1L), eq(SubscriptionStatus.ACTIVE), any(Instant.class)))
                .thenReturn(List.of(activeSub));

        SubscriptionStatusResponse status = subscriptionService.checkSubscriptionStatus("user@example.com");

        assertThat(status.hasActiveSubscription()).isTrue();
        assertThat(status.activeSubscription()).isNotNull();
        assertThat(status.activeSubscription().id()).isEqualTo(5L);
    }

    @Test
    void checkSubscriptionStatus_WhenInactive_ReturnsInactiveResponse() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(testUser));
        when(subscriptionRepository.findActiveSubscriptions(eq(1L), eq(SubscriptionStatus.ACTIVE), any(Instant.class)))
                .thenReturn(List.of());

        SubscriptionStatusResponse status = subscriptionService.checkSubscriptionStatus("user@example.com");

        assertThat(status.hasActiveSubscription()).isFalse();
        assertThat(status.activeSubscription()).isNull();
    }

    @Test
    void hasActiveSubscription_ChecksCorrectly() {
        when(subscriptionRepository.existsByUserIdAndStatusAndEndDateAfter(eq(1L), eq(SubscriptionStatus.ACTIVE), any(Instant.class)))
                .thenReturn(true);

        boolean hasSub = subscriptionService.hasActiveSubscription(1L);

        assertThat(hasSub).isTrue();
    }
}
