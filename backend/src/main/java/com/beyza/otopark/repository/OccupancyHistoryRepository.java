package com.beyza.otopark.repository;

import com.beyza.otopark.entity.OccupancyHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface OccupancyHistoryRepository extends JpaRepository<OccupancyHistory, Long> {

    List<OccupancyHistory> findByParkingLotIdAndRecordedAtAfterOrderByRecordedAtAsc(
            Long parkingLotId, LocalDateTime after);
}