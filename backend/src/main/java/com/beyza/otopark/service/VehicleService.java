package com.beyza.otopark.service;

import com.beyza.otopark.dto.VehicleRequest;
import com.beyza.otopark.dto.VehicleResponse;
import com.beyza.otopark.entity.User;
import com.beyza.otopark.entity.Vehicle;
import com.beyza.otopark.repository.ReservationRepository;
import com.beyza.otopark.repository.SubscriptionRepository;
import com.beyza.otopark.repository.UserRepository;
import com.beyza.otopark.repository.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class VehicleService {

    // Türk plakası: il kodu (01-81) + 1-3 harf + 2-4 rakam. Örn: 34ABC123
    private static final Pattern PLATE_PATTERN =
            Pattern.compile("^(0[1-9]|[1-7][0-9]|8[01])([A-Z]{1,3})([0-9]{2,4})$");

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final SubscriptionRepository subscriptionRepository;

    public VehicleService(VehicleRepository vehicleRepository,
                          UserRepository userRepository,
                          ReservationRepository reservationRepository,
                          SubscriptionRepository subscriptionRepository) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    // READ
    @Transactional(readOnly = true)
    public List<VehicleResponse> list(String email) {
        User user = getUser(email);
        return vehicleRepository.findByUserId(user.getId()).stream()
                .map(VehicleResponse::from)
                .toList();
    }

    // CREATE
    @Transactional
    public VehicleResponse create(String email, VehicleRequest request) {
        User user = getUser(email);
        String plate = normalizePlate(request.plate());

        if (vehicleRepository.existsByPlate(plate)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu plaka zaten kayıtlı");
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setUser(user);
        apply(vehicle, plate, request);
        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    // UPDATE
    @Transactional
    public VehicleResponse update(String email, Long id, VehicleRequest request) {
        Vehicle vehicle = getOwnedVehicle(email, id);
        String plate = normalizePlate(request.plate());

        if (vehicleRepository.existsByPlateAndIdNot(plate, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu plaka zaten kayıtlı");
        }

        apply(vehicle, plate, request);
        return VehicleResponse.from(vehicle);   // save() gerekmez: dirty checking
    }

    // DELETE
    @Transactional
    public void delete(String email, Long id) {
        Vehicle vehicle = getOwnedVehicle(email, id);

        if (reservationRepository.existsByVehicleId(id) || subscriptionRepository.existsByVehicleId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Bu araca ait rezervasyon veya abonelik olduğu için silinemez");
        }
        vehicleRepository.delete(vehicle);
    }

    // --- Yardımcı metotlar ---

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    // Araç yoksa da başkasınınsa da 404: başkasının aracının var olduğunu bile belli etmiyoruz
    private Vehicle getOwnedVehicle(String email, Long id) {
        User user = getUser(email);
        return vehicleRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Araç bulunamadı"));
    }

    // "34abc123", "34 ABC 123", "34  abc  123" -> hepsi "34 ABC 123" olur
    private String normalizePlate(String raw) {
        String compact = raw.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        Matcher m = PLATE_PATTERN.matcher(compact);
        if (!m.matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Geçersiz plaka. Örnek: 34 ABC 123");
        }
        return m.group(1) + " " + m.group(2) + " " + m.group(3);
    }

    private void apply(Vehicle vehicle, String plate, VehicleRequest request) {
        vehicle.setPlate(plate);
        vehicle.setBrand(blankToNull(request.brand()));
        vehicle.setModel(blankToNull(request.model()));
        vehicle.setColor(blankToNull(request.color()));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}