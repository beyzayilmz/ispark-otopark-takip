package com.beyza.otopark.dto;

import com.beyza.otopark.entity.Reservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long parkingLotId,
        String parkingLotName,
        String district,
        String vehiclePlate,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String status,
        BigDecimal totalPrice,
        LocalDateTime createdAt
) {
    public static ReservationResponse from(Reservation r) {
        var lot = r.getParkingLot();
        return new ReservationResponse(
                r.getId(),
                lot.getId(),
                lot.getName(),
                lot.getDistrict() != null ? lot.getDistrict().getName() : null,
                r.getVehicle().getPlate(),
                r.getStartTime(),
                r.getEndTime(),
                r.getStatus().name(),
                r.getTotalPrice(),
                r.getCreatedAt());
    }
}