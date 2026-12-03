package com.beyza.otopark.controller;

import com.beyza.otopark.dto.VehicleRequest;
import com.beyza.otopark.dto.VehicleResponse;
import com.beyza.otopark.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    // authentication.getName() = JWT'deki e-posta. Kullanıcı kimliği her zaman token'dan gelir.

    @GetMapping
    public List<VehicleResponse> list(Authentication authentication) {
        return vehicleService.list(authentication.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create(Authentication authentication,
                                  @Valid @RequestBody VehicleRequest request) {
        return vehicleService.create(authentication.getName(), request);
    }

    @PutMapping("/{id}")
    public VehicleResponse update(Authentication authentication, @PathVariable Long id,
                                  @Valid @RequestBody VehicleRequest request) {
        return vehicleService.update(authentication.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication, @PathVariable Long id) {
        vehicleService.delete(authentication.getName(), id);
    }
}