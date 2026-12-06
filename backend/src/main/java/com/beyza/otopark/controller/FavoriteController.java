package com.beyza.otopark.controller;

import com.beyza.otopark.dto.ParkingLotResponse;
import com.beyza.otopark.service.FavoriteService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public List<ParkingLotResponse> list(Authentication authentication) {
        return favoriteService.list(authentication.getName());
    }

    @GetMapping("/ids")
    public List<Long> ids(Authentication authentication) {
        return favoriteService.ids(authentication.getName());
    }

    @PostMapping("/{parkingLotId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void add(Authentication authentication, @PathVariable Long parkingLotId) {
        favoriteService.add(authentication.getName(), parkingLotId);
    }

    @DeleteMapping("/{parkingLotId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(Authentication authentication, @PathVariable Long parkingLotId) {
        favoriteService.remove(authentication.getName(), parkingLotId);
    }
}