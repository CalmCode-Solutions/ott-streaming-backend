package com.example.ott.controller;

import com.example.ott.config.JwtProperties;
import com.example.ott.dto.request.SubscribeRequest;
import com.example.ott.dto.response.SubscriptionPlanResponse;
import com.example.ott.dto.response.SubscriptionResponse;
import com.example.ott.dto.response.SubscriptionStatusResponse;
import com.example.ott.entity.SubscriptionStatus;
import com.example.ott.security.CustomUserDetailsService;
import com.example.ott.security.JwtService;
import com.example.ott.security.SecurityConfig;
import com.example.ott.service.SubscriptionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SubscriptionController.class)
@Import(SecurityConfig.class)
class SubscriptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SubscriptionService subscriptionService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService userDetailsService;

    @MockBean
    private JwtProperties jwtProperties;

    @Test
    void getPlans_PublicAccess_ReturnsOk() throws Exception {
        SubscriptionPlanResponse plan = new SubscriptionPlanResponse(
                1L, "Basic", new BigDecimal("9.99"), "720p", 1, true, Instant.now()
        );
        when(subscriptionService.getActivePlans()).thenReturn(List.of(plan));

        mockMvc.perform(get("/api/plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Basic"))
                .andExpect(jsonPath("$[0].price").value(9.99));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = "USER")
    void subscribe_WhenAuthenticated_ReturnsCreated() throws Exception {
        SubscribeRequest request = new SubscribeRequest(1L);
        SubscriptionPlanResponse plan = new SubscriptionPlanResponse(
                1L, "Basic", new BigDecimal("9.99"), "720p", 1, true, Instant.now()
        );
        SubscriptionResponse response = new SubscriptionResponse(
                10L, 1L, plan, SubscriptionStatus.ACTIVE, Instant.now(), Instant.now().plusSeconds(86400 * 30)
        );

        when(subscriptionService.subscribe(eq("user@example.com"), any(SubscribeRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/subscriptions")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void subscribe_WhenUnauthenticated_ReturnsUnauthorized() throws Exception {
        SubscribeRequest request = new SubscribeRequest(1L);

        mockMvc.perform(post("/api/subscriptions")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = "USER")
    void checkStatus_WhenAuthenticated_ReturnsOk() throws Exception {
        SubscriptionPlanResponse plan = new SubscriptionPlanResponse(
                1L, "Basic", new BigDecimal("9.99"), "720p", 1, true, Instant.now()
        );
        SubscriptionResponse sub = new SubscriptionResponse(
                10L, 1L, plan, SubscriptionStatus.ACTIVE, Instant.now(), Instant.now().plusSeconds(86400 * 30)
        );
        when(subscriptionService.checkSubscriptionStatus("user@example.com"))
                .thenReturn(SubscriptionStatusResponse.active(sub));

        mockMvc.perform(get("/api/subscriptions/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasActiveSubscription").value(true))
                .andExpect(jsonPath("$.activeSubscription.id").value(10L));
    }
}
