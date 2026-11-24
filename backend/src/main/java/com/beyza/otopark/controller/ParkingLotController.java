package com.beyza.otopark.controller;

import com.beyza.otopark.dto.OccupancyPoint;
import com.beyza.otopark.dto.ParkingLotResponse;
import com.beyza.otopark.service.ParkingLotQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/parking-lots")
public class ParkingLotController {

    private final ParkingLotQueryService queryService;

    public ParkingLotController(ParkingLotQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public List<ParkingLotResponse> search(@RequestParam(required = false) String district,
                                           @RequestParam(required = false) String type,
                                           @RequestParam(defaultValue = "false") boolean onlyAvailable) {
        return queryService.search(district, type, onlyAvailable);
    }

    @GetMapping("/{id}")
    public ParkingLotResponse get(@PathVariable Long id) {
        return queryService.get(id);
    }

    @GetMapping("/{id}/occupancy")
    public List<OccupancyPoint> occupancy(@PathVariable Long id,
                                          @RequestParam(defaultValue = "12") int hours) {
        return queryService.occupancy(id, hours);
    }
}
