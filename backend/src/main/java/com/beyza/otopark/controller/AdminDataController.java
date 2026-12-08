package com.beyza.otopark.controller;

import com.beyza.otopark.dto.AdminUserRow;
import com.beyza.otopark.entity.Reservation;
import com.beyza.otopark.entity.ReservationStatus;
import com.beyza.otopark.entity.Subscription;
import com.beyza.otopark.entity.SubscriptionStatus;
import com.beyza.otopark.repository.ReservationRepository;
import com.beyza.otopark.repository.SubscriptionRepository;
import com.beyza.otopark.repository.UserRepository;
import com.beyza.otopark.repository.VehicleRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Admin paneli: kullanıcılar ve rezervasyonlar için salt okunur listeler. */
@Controller
@RequestMapping("/admin")
public class AdminDataController {

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final ReservationRepository reservationRepository;
    private final SubscriptionRepository subscriptionRepository;

    public AdminDataController(UserRepository userRepository,
                               VehicleRepository vehicleRepository,
                               ReservationRepository reservationRepository,
                               SubscriptionRepository subscriptionRepository) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.reservationRepository = reservationRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @GetMapping("/users")
    public String users(Model model) {
        // Araç sayılarını tek sorguda al: { userId -> adet }
        Map<Long, Long> vehicleCounts = vehicleRepository.countPerUser().stream()
                .collect(Collectors.toMap(r -> (Long) r[0], r -> (Long) r[1]));

        List<AdminUserRow> rows = userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(u -> new AdminUserRow(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(),
                        u.getRole().name(), u.getCreatedAt(), vehicleCounts.getOrDefault(u.getId(), 0L)))
                .toList();

        model.addAttribute("users", rows);
        return "admin/users";
    }

    @GetMapping("/reservations")
    public String reservations(@RequestParam(required = false) String status, Model model) {
        ReservationStatus filter = parseStatus(status);
        List<Reservation> reservations = (filter == null)
                ? reservationRepository.findAllByOrderByStartTimeDesc()
                : reservationRepository.findByStatusOrderByStartTimeDesc(filter);

        model.addAttribute("reservations", reservations);
        model.addAttribute("status", filter == null ? "ALL" : filter.name());
        return "admin/reservations";
    }

    @GetMapping("/subscriptions")
    public String subscriptions(@RequestParam(required = false) String status, Model model) {
        SubscriptionStatus filter = null;
        if (status != null && !status.isBlank()) {
            try {
                filter = SubscriptionStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException ignored) {
                // geçersiz değer: filtre yok
            }
        }
        List<Subscription> subscriptions = (filter == null)
                ? subscriptionRepository.findAllByOrderByStartDateDesc()
                : subscriptionRepository.findByStatusOrderByStartDateDesc(filter);

        model.addAttribute("subscriptions", subscriptions);
        model.addAttribute("status", filter == null ? "ALL" : filter.name());
        return "admin/subscriptions";
    }

    // Geçersiz bir değer gelirse filtre uygulanmaz (hata yerine "Tümü")
    private ReservationStatus parseStatus(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return ReservationStatus.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
