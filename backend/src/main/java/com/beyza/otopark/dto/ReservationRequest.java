package com.beyza.otopark.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ReservationRequest(
        @NotNull(message = "Otopark seçilmeli") Long parkingLotId,
        @NotNull(message = "Araç seçilmeli") Long vehicleId,
        @NotNull(message = "Başlangıç zamanı zorunlu") LocalDateTime startTime,
        @NotNull(message = "Bitiş zamanı zorunlu") LocalDateTime endTime
) {}