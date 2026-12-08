package com.beyza.otopark.service;

import com.beyza.otopark.dto.PlanResponse;
import com.beyza.otopark.dto.SubscriptionRequest;
import com.beyza.otopark.dto.SubscriptionResponse;
import com.beyza.otopark.entity.ParkingLot;
import com.beyza.otopark.entity.Subscription;
import com.beyza.otopark.entity.SubscriptionPlan;
import com.beyza.otopark.entity.SubscriptionStatus;
import com.beyza.otopark.entity.User;
import com.beyza.otopark.entity.Vehicle;
import com.beyza.otopark.repository.ParkingLotRepository;
import com.beyza.otopark.repository.SubscriptionPlanRepository;
import com.beyza.otopark.repository.SubscriptionRepository;
import com.beyza.otopark.repository.UserRepository;
import com.beyza.otopark.repository.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository planRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingLotRepository parkingLotRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository,
                               SubscriptionPlanRepository planRepository,
                               UserRepository userRepository,
                               VehicleRepository vehicleRepository,
                               ParkingLotRepository parkingLotRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.parkingLotRepository = parkingLotRepository;
    }

    // Satın alınabilir paketler: admin'in "aktif" bıraktıkları
    @Transactional(readOnly = true)
    public List<PlanResponse> plans() {
        return planRepository.findByActiveTrueOrderByPriceAsc().stream()
                .map(PlanResponse::from)
                .toList();
    }

    // READ
    @Transactional
    public List<SubscriptionResponse> list(String email) {
        User user = getUser(email);
        return loadAndExpire(user).stream().map(SubscriptionResponse::from).toList();
    }

    // CREATE (satın alma)
    @Transactional
    public SubscriptionResponse create(String email, SubscriptionRequest request) {
        User user = getUser(email);

        SubscriptionPlan plan = planRepository.findById(request.planId())
                .filter(SubscriptionPlan::getActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paket bulunamadı"));

        Vehicle vehicle = vehicleRepository.findByIdAndUserId(request.vehicleId(), user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Araç bulunamadı"));

        ParkingLot lot = parkingLotRepository.findById(request.parkingLotId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Otopark bulunamadı"));

        // Önce süresi dolanları kapat, sonra bu araç için BU otoparkta aktif abonelik var mı bak.
        // Aynı araç farklı otoparklarda (ör. ev ve iş) ayrı aboneliklere sahip olabilir.
        boolean hasActive = loadAndExpire(user).stream()
                .anyMatch(s -> s.getStatus() == SubscriptionStatus.ACTIVE
                        && s.getVehicle().getId().equals(vehicle.getId())
                        && s.getParkingLot().getId().equals(lot.getId()));
        if (hasActive) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Bu aracın bu otoparkta zaten aktif bir aboneliği var");
        }

        LocalDate today = LocalDate.now();
        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setPlan(plan);
        subscription.setVehicle(vehicle);
        subscription.setParkingLot(lot);
        subscription.setStartDate(today);
        subscription.setEndDate(today.plusDays(plan.getDurationDays()));
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        return SubscriptionResponse.from(subscriptionRepository.save(subscription));
    }

    // UPDATE (iptal): soft delete
    @Transactional
    public SubscriptionResponse cancel(String email, Long id) {
        User user = getUser(email);
        Subscription subscription = subscriptionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Abonelik bulunamadı"));

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sadece aktif abonelikler iptal edilebilir");
        }
        subscription.setStatus(SubscriptionStatus.CANCELLED);
        return SubscriptionResponse.from(subscription);
    }

    // --- Yardımcı metotlar ---

    // Kullanıcının aboneliklerini getirir; bitiş tarihi geçmiş aktifleri EXPIRED yapar (dirty checking)
    private List<Subscription> loadAndExpire(User user) {
        LocalDate today = LocalDate.now();
        List<Subscription> list = subscriptionRepository.findByUserIdOrderByStartDateDesc(user.getId());
        list.stream()
                .filter(s -> s.getStatus() == SubscriptionStatus.ACTIVE && s.getEndDate().isBefore(today))
                .forEach(s -> s.setStatus(SubscriptionStatus.EXPIRED));
        return list;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}