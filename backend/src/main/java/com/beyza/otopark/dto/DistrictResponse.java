package com.beyza.otopark.dto;

public record DistrictResponse(Long id, String name, long lotCount, long emptyCapacity,
                               long capacity, int occupancyPercent) {

    public static DistrictResponse from(DistrictSummary s) {
        return new DistrictResponse(s.id(), s.name(), s.lotCount(), s.emptyCapacity(), s.capacity(),
                Occupancy.percent(s.emptyCapacity(), s.capacity()));
    }
}
