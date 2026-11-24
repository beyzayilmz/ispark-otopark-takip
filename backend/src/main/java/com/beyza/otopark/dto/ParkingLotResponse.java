package com.beyza.otopark.dto;

import com.beyza.otopark.entity.ParkingLot;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ParkingLotResponse(
        Long id,
        Integer isparkId,
        String name,
        String district,
        String type,
        Double latitude,
        Double longitude,
        Integer capacity,
        Integer emptyCapacity,
        int occupancyPercent,
        String workHours,
        Integer freeTime,
        BigDecimal monthlyFee,
        Boolean open,
        LocalDateTime lastSyncedAt
) {
    public static ParkingLotResponse from(ParkingLot p) {
        return new ParkingLotResponse(
                p.getId(), p.getIsparkId(), p.getName(),
                p.getDistrict() != null ? p.getDistrict().getName() : null,
                p.getLotType(), p.getLatitude(), p.getLongitude(),
                p.getCapacity(), p.getEmptyCapacity(),
                Occupancy.percent(p.getEmptyCapacity(), p.getCapacity()),
                p.getWorkHours(), p.getFreeTime(), p.getMonthlyFee(),
                p.getOpen(), p.getLastSyncedAt());
    }
}
