package com.beyza.otopark.dto;

import com.beyza.otopark.entity.Vehicle;

import java.time.LocalDateTime;

public record VehicleResponse(
        Long id,
        String plate,
        String brand,
        String model,
        String color,
        LocalDateTime createdAt
) {
    public static VehicleResponse from(Vehicle v) {
        return new VehicleResponse(v.getId(), v.getPlate(), v.getBrand(),
                v.getModel(), v.getColor(), v.getCreatedAt());
    }
}