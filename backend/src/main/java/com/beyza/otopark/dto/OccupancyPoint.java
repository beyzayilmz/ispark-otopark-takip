package com.beyza.otopark.dto;

import java.time.LocalDateTime;

public record OccupancyPoint(LocalDateTime hour, int emptyCapacity, int occupancyPercent) {}
