package com.beyza.otopark.service;

import com.beyza.otopark.dto.ReservationRequest;
import com.beyza.otopark.dto.ReservationResponse;
import com.beyza.otopark.entity.ParkingLot;
import com.beyza.otopark.entity.Reservation;
import com.beyza.otopark.entity.ReservationStatus;
import com.beyza.otopark.entity.User;
import com.beyza.otopark.entity.Vehicle;
import com.beyza.otopark.repository.ParkingLotRepository;
import com.beyza.otopark.repository.ReservationRepository;
import com.beyza.otopark.repository.UserRepository;
import com.beyza.otopark.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReservationService {

    private static final Duration MIN_DURATION = Duration.ofMinutes(30);
    private static final Duration MAX_DURATION = Duration.ofHours(24);
    private static final int MAX_DAYS_AHEAD = 30;

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingLotRepository parkingLotRepository;
    private final BigDecimal hourlyRate;

    public ReservationService(ReservationRepository reservationRepository,
                              UserRepository userRepository,
                              VehicleRepository vehicleRepository,
                              ParkingLotRepository parkingLotRepository,
                              @Value("${app.reservation.hourly-rate}") BigDecimal hourlyRate) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.parkingLotRepository = parkingLotRepository;
        this.hourlyRate = hourlyRate;
    }

    // READ: süresi dolmuş aktif rezervasyonları listelerken "tamamlandı" yapar
    @Transactional
    public List<ReservationResponse> list(String email) {
        User user = getUser(email);
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> reservations = reservationRepository.findByUserIdOrderByStartTimeDesc(user.getId());

        reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.ACTIVE && r.getEndTime().isBefore(now))
                .forEach(r -> r.setStatus(ReservationStatus.COMPLETED));   // dirty checking ile kaydedilir

        return reservations.stream().map(ReservationResponse::from).toList();
    }

    // CREATE
    @Transactional
    public ReservationResponse create(String email, ReservationRequest request) {
        User user = getUser(email);
        LocalDateTime start = request.startTime().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime end = request.endTime().truncatedTo(ChronoUnit.MINUTES);
        validateTimes(start, end);

        Vehicle vehicle = vehicleRepository.findByIdAndUserId(request.vehicleId(), user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Araç bulunamadı"));

        ParkingLot lot = parkingLotRepository.findById(request.parkingLotId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Otopark bulunamadı"));

        if (Boolean.FALSE.equals(lot.getOpen())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu otopark şu anda kapalı");
        }
        if (lot.getEmptyCapacity() == null || lot.getEmptyCapacity() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu otoparkta şu anda boş yer yok");
        }
        if (reservationRepository.existsByVehicleIdAndStatusAndStartTimeBeforeAndEndTimeAfter(
                vehicle.getId(), ReservationStatus.ACTIVE, end, start)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Bu aracın bu saatlerle çakışan bir rezervasyonu var");
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setVehicle(vehicle);
        reservation.setParkingLot(lot);
        reservation.setStartTime(start);
        reservation.setEndTime(end);
        reservation.setStatus(ReservationStatus.ACTIVE);
        reservation.setTotalPrice(calculatePrice(start, end));

        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    // UPDATE (iptal): kayıt silinmez, durumu CANCELLED olur (soft delete)
    @Transactional
    public ReservationResponse cancel(String email, Long id) {
        User user = getUser(email);
        Reservation reservation = reservationRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rezervasyon bulunamadı"));

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sadece aktif rezervasyonlar iptal edilebilir");
        }
        if (!reservation.getStartTime().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Başlamış bir rezervasyon iptal edilemez");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        return ReservationResponse.from(reservation);
    }

    // --- Yardımcı metotlar ---

    private void validateTimes(LocalDateTime start, LocalDateTime end) {
        LocalDateTime now = LocalDateTime.now();

        if (start.isBefore(now.minusMinutes(5))) {
            throw badRequest("Başlangıç zamanı geçmişte olamaz");
        }
        if (!end.isAfter(start)) {
            throw badRequest("Bitiş zamanı başlangıçtan sonra olmalı");
        }
        Duration duration = Duration.between(start, end);
        if (duration.compareTo(MIN_DURATION) < 0) {
            throw badRequest("Rezervasyon en az 30 dakika olmalı");
        }
        if (duration.compareTo(MAX_DURATION) > 0) {
            throw badRequest("Rezervasyon en fazla 24 saat olabilir");
        }
        if (start.isAfter(now.plusDays(MAX_DAYS_AHEAD))) {
            throw badRequest("En fazla 30 gün sonrası için rezervasyon yapılabilir");
        }
    }

    // Başlayan her saat ücretlendirilir: 1 saat 10 dk -> 2 saat
    private BigDecimal calculatePrice(LocalDateTime start, LocalDateTime end) {
        long minutes = Duration.between(start, end).toMinutes();
        long hours = (minutes + 59) / 60;
        return hourlyRate.multiply(BigDecimal.valueOf(hours));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}