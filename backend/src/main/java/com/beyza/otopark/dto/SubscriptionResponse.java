package com.beyza.otopark.dto;

import com.beyza.otopark.entity.Subscription;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SubscriptionResponse(
        Long id,
        String planName,
        Integer durationDays,
        BigDecimal price,
        String vehiclePlate,
        String parkingLotName,
        String district,
        LocalDate startDate,
        LocalDate endDate,
        String status
) {
    public static SubscriptionResponse from(Subscription s) {
        var lot = s.getParkingLot();
        return new SubscriptionResponse(
                s.getId(),
                s.getPlan().getName(),
                s.getPlan().getDurationDays(),
                s.getPlan().getPrice(),
                s.getVehicle().getPlate(),
                lot.getName(),
                lot.getDistrict() != null ? lot.getDistrict().getName() : null,
                s.getStartDate(),
                s.getEndDate(),
                s.getStatus().name());
    }
}