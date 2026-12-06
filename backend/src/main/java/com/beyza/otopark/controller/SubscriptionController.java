package com.beyza.otopark.controller;

import com.beyza.otopark.dto.PlanResponse;
import com.beyza.otopark.dto.SubscriptionRequest;
import com.beyza.otopark.dto.SubscriptionResponse;
import com.beyza.otopark.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/plans")
    public List<PlanResponse> plans() {
        return subscriptionService.plans();
    }

    @GetMapping
    public List<SubscriptionResponse> list(Authentication authentication) {
        return subscriptionService.list(authentication.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionResponse create(Authentication authentication,
                                       @Valid @RequestBody SubscriptionRequest request) {
        return subscriptionService.create(authentication.getName(), request);
    }

    @PatchMapping("/{id}/cancel")
    public SubscriptionResponse cancel(Authentication authentication, @PathVariable Long id) {
        return subscriptionService.cancel(authentication.getName(), id);
    }
}