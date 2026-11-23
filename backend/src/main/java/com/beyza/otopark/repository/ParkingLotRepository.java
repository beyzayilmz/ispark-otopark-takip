package com.beyza.otopark.repository;

import com.beyza.otopark.entity.ParkingLot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ParkingLotRepository extends JpaRepository<ParkingLot, Long> {

    Optional<ParkingLot> findByIsparkId(Integer isparkId);

    List<ParkingLot> findByDistrictId(Long districtId);

    List<ParkingLot> findByNameContainingIgnoreCase(String name);
}