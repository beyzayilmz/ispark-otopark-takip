package com.beyza.otopark.controller;

import com.beyza.otopark.dto.ReservationRequest;
import com.beyza.otopark.dto.ReservationResponse;
import com.beyza.otopark.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<ReservationResponse> list(Authentication authentication) {
        return reservationService.list(authentication.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(Authentication authentication,
                                      @Valid @RequestBody ReservationRequest request) {
        return reservationService.create(authentication.getName(), request);
    }

    // PATCH: kaydın sadece bir alanı (status) değişiyor
    @PatchMapping("/{id}/cancel")
    public ReservationResponse cancel(Authentication authentication, @PathVariable Long id) {
        return reservationService.cancel(authentication.getName(), id);
    }
}