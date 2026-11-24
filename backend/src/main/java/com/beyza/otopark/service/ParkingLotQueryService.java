package com.beyza.otopark.service;

import com.beyza.otopark.dto.DistrictResponse;
import com.beyza.otopark.dto.Occupancy;
import com.beyza.otopark.dto.OccupancyPoint;
import com.beyza.otopark.dto.ParkingLotResponse;
import com.beyza.otopark.entity.OccupancyHistory;
import com.beyza.otopark.entity.ParkingLot;
import com.beyza.otopark.repository.OccupancyHistoryRepository;
import com.beyza.otopark.repository.ParkingLotRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ParkingLotQueryService {

    private final ParkingLotRepository parkingLotRepository;
    private final OccupancyHistoryRepository occupancyHistoryRepository;

    public ParkingLotQueryService(ParkingLotRepository parkingLotRepository,
                                  OccupancyHistoryRepository occupancyHistoryRepository) {
        this.parkingLotRepository = parkingLotRepository;
        this.occupancyHistoryRepository = occupancyHistoryRepository;
    }

    public List<DistrictResponse> districts() {
        return parkingLotRepository.summarizeByDistrict().stream()
                .map(DistrictResponse::from)
                .toList();
    }

    public List<ParkingLotResponse> search(String district, String type, boolean onlyAvailable) {
        return parkingLotRepository.search(blankToNull(district), blankToNull(type), onlyAvailable).stream()
                .map(ParkingLotResponse::from)
                .toList();
    }

    public ParkingLotResponse get(Long id) {
        return ParkingLotResponse.from(findLot(id));
    }

    /** Son N saatin doluluğunu saat saat ortalamasını alarak döner (5 dk'lık kayıtlar → saatlik nokta). */
    public List<OccupancyPoint> occupancy(Long id, int hours) {
        ParkingLot lot = findLot(id);
        int h = Math.max(1, Math.min(hours, 72));
        LocalDateTime since = LocalDateTime.now().minusHours(h);

        List<OccupancyHistory> rows = occupancyHistoryRepository
                .findByParkingLotIdAndRecordedAtAfterOrderByRecordedAtAsc(id, since);

        Map<LocalDateTime, Double> avgByHour = rows.stream().collect(Collectors.groupingBy(
                r -> r.getRecordedAt().truncatedTo(ChronoUnit.HOURS),
                TreeMap::new,
                Collectors.averagingInt(OccupancyHistory::getEmptyCapacity)));

        return avgByHour.entrySet().stream()
                .map(e -> {
                    int empty = (int) Math.round(e.getValue());
                    return new OccupancyPoint(e.getKey(), empty, Occupancy.percent(empty, lot.getCapacity()));
                })
                .toList();
    }

    private ParkingLot findLot(Long id) {
        return parkingLotRepository.findWithDistrictById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Otopark bulunamadı"));
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
