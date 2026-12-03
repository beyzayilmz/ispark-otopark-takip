package com.beyza.otopark.repository;

import com.beyza.otopark.entity.Reservation;
import com.beyza.otopark.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserIdOrderByStartTimeDesc(Long userId);

    long countByStatus(ReservationStatus status);

    boolean existsByVehicleId(Long vehicleId);
}