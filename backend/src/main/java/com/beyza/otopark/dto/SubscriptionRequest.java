package com.beyza.otopark.dto;

import jakarta.validation.constraints.NotNull;

public record SubscriptionRequest(
        @NotNull(message = "Paket seçilmeli") Long planId,
        @NotNull(message = "Araç seçilmeli") Long vehicleId,
        @NotNull(message = "Otopark seçilmeli") Long parkingLotId
) {}