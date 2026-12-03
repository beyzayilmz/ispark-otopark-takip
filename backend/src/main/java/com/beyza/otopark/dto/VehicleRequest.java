package com.beyza.otopark.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VehicleRequest(
        @NotBlank(message = "Plaka zorunlu")
        @Size(max = 15, message = "Plaka en fazla 15 karakter olabilir")
        String plate,

        @Size(max = 50, message = "Marka en fazla 50 karakter olabilir")
        String brand,

        @Size(max = 50, message = "Model en fazla 50 karakter olabilir")
        String model,

        @Size(max = 30, message = "Renk en fazla 30 karakter olabilir")
        String color
) {}