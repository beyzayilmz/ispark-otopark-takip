package com.beyza.otopark.dto;

import com.beyza.otopark.entity.SubscriptionPlan;

import java.math.BigDecimal;

public record PlanResponse(Long id, String name, String description, Integer durationDays, BigDecimal price) {

    public static PlanResponse from(SubscriptionPlan p) {
        return new PlanResponse(p.getId(), p.getName(), p.getDescription(), p.getDurationDays(), p.getPrice());
    }
}