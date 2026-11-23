package com.beyza.otopark.service;

import com.beyza.otopark.client.IsparkClient;
import com.beyza.otopark.dto.IsparkParkDto;
import com.beyza.otopark.entity.District;
import com.beyza.otopark.entity.OccupancyHistory;
import com.beyza.otopark.entity.ParkingLot;
import com.beyza.otopark.repository.DistrictRepository;
import com.beyza.otopark.repository.OccupancyHistoryRepository;
import com.beyza.otopark.repository.ParkingLotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class IsparkSyncService {

    private static final Logger log = LoggerFactory.getLogger(IsparkSyncService.class);
    private static final Locale TR = Locale.forLanguageTag("tr");

    public record SyncResult(int total, int created, int updated, long durationMs) {}

    private final IsparkClient isparkClient;
    private final ParkingLotRepository parkingLotRepository;
    private final DistrictRepository districtRepository;
    private final OccupancyHistoryRepository occupancyHistoryRepository;

    public IsparkSyncService(IsparkClient isparkClient,
                             ParkingLotRepository parkingLotRepository,
                             DistrictRepository districtRepository,
                             OccupancyHistoryRepository occupancyHistoryRepository) {
        this.isparkClient = isparkClient;
        this.parkingLotRepository = parkingLotRepository;
        this.districtRepository = districtRepository;
        this.occupancyHistoryRepository = occupancyHistoryRepository;
    }

    @Transactional
    public SyncResult sync() {
        long start = System.currentTimeMillis();
        LocalDateTime now = LocalDateTime.now();

        List<IsparkParkDto> parks = isparkClient.fetchParks();

        // Mevcut kayıtları tek sorguda belleğe al (her otopark için ayrı sorgu atmamak için)
        Map<String, District> districts = districtRepository.findAll().stream()
                .collect(Collectors.toMap(District::getName, Function.identity()));
        Map<Integer, ParkingLot> existing = parkingLotRepository.findAll().stream()
                .collect(Collectors.toMap(ParkingLot::getIsparkId, Function.identity()));

        List<ParkingLot> toSave = new ArrayList<>();
        List<OccupancyHistory> history = new ArrayList<>();
        int created = 0, updated = 0;

        for (IsparkParkDto dto : parks) {
            if (dto.parkID() == null || dto.parkName() == null) {
                continue;
            }

            ParkingLot lot = existing.get(dto.parkID());
            if (lot == null) {
                lot = new ParkingLot();
                lot.setIsparkId(dto.parkID());
                created++;
            } else {
                updated++;
            }

            lot.setName(dto.parkName().trim());
            lot.setDistrict(findOrCreateDistrict(dto.district(), districts));
            lot.setLotType(titleCase(dto.parkType()));
            lot.setLatitude(parseDouble(dto.lat()));
            lot.setLongitude(parseDouble(dto.lng()));
            lot.setCapacity(dto.capacity());
            lot.setEmptyCapacity(dto.emptyCapacity());
            lot.setWorkHours(dto.workHours());
            lot.setFreeTime(dto.freeTime());
            lot.setOpen(dto.isOpen() != null && dto.isOpen() == 1);
            lot.setLastSyncedAt(now);
            toSave.add(lot);
        }

        parkingLotRepository.saveAll(toSave);

        for (ParkingLot lot : toSave) {
            if (lot.getEmptyCapacity() != null) {
                history.add(new OccupancyHistory(lot, lot.getEmptyCapacity(), now));
            }
        }
        occupancyHistoryRepository.saveAll(history);

        SyncResult result = new SyncResult(toSave.size(), created, updated,
                System.currentTimeMillis() - start);
        log.info("İSPARK senkronizasyonu: {} otopark ({} yeni, {} güncellendi), {} ms",
                result.total(), result.created(), result.updated(), result.durationMs());
        return result;
    }

    private District findOrCreateDistrict(String raw, Map<String, District> cache) {
        String name = titleCase(raw);
        if (name == null) {
            return null;
        }
        return cache.computeIfAbsent(name, n -> districtRepository.save(new District(n)));
    }

    /** "ŞİŞLİ" → "Şişli", "KAPALI OTOPARK" → "Kapalı Otopark" (Türkçe kurallarıyla) */
    static String titleCase(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return Arrays.stream(s.trim().toLowerCase(TR).split("\\s+"))
                .map(w -> w.substring(0, 1).toUpperCase(TR) + w.substring(1))
                .collect(Collectors.joining(" "));
    }

    private static Double parseDouble(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}