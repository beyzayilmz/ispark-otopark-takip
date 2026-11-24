package com.beyza.otopark.controller;

import com.beyza.otopark.dto.DistrictResponse;
import com.beyza.otopark.service.ParkingLotQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/districts")
public class DistrictController {

    private final ParkingLotQueryService queryService;

    public DistrictController(ParkingLotQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public List<DistrictResponse> list() {
        return queryService.districts();
    }
}
