package com.beyza.otopark.repository;

import com.beyza.otopark.entity.Subscription;
import com.beyza.otopark.entity.SubscriptionStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByUserIdOrderByStartDateDesc(Long userId);

    boolean existsByVehicleIdAndStatus(Long vehicleId, SubscriptionStatus status);
    boolean existsByPlanId(Long planId);
    boolean existsByVehicleId(Long vehicleId);

    Optional<Subscription> findByIdAndUserId(Long id, Long userId);

    // Admin: tüm abonelikler, ilişkili kayıtlar tek sorguda (N+1 önlenir)
    @EntityGraph(attributePaths = {"user", "vehicle", "plan", "parkingLot", "parkingLot.district"})
    List<Subscription> findAllByOrderByStartDateDesc();

    @EntityGraph(attributePaths = {"user", "vehicle", "plan", "parkingLot", "parkingLot.district"})
    List<Subscription> findByStatusOrderByStartDateDesc(SubscriptionStatus status);
}
