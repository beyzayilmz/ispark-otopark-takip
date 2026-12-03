package com.beyza.otopark.repository;

import com.beyza.otopark.entity.Reservation;
import com.beyza.otopark.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserIdOrderByStartTimeDesc(Long userId);

    long countByStatus(ReservationStatus status);

    boolean existsByVehicleId(Long vehicleId);

    // Rezervasyonu sadece sahibiyse getir
    Optional<Reservation> findByIdAndUserId(Long id, Long userId);

    // Çakışma kontrolü: mevcut.başlangıç < yeni.bitiş VE mevcut.bitiş > yeni.başlangıç
    boolean existsByVehicleIdAndStatusAndStartTimeBeforeAndEndTimeAfter(
            Long vehicleId, ReservationStatus status, LocalDateTime newEnd, LocalDateTime newStart);
}