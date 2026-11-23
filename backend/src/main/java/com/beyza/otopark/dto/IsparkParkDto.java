package com.beyza.otopark.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record IsparkParkDto(
        Integer parkID,
        String parkName,
        String lat,
        String lng,
        Integer capacity,
        Integer emptyCapacity,
        String workHours,
        String parkType,
        Integer freeTime,
        String district,
        Integer isOpen
) {}