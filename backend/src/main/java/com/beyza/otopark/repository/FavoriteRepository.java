package com.beyza.otopark.repository;

import com.beyza.otopark.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    List<Favorite> findByUserId(Long userId);

    Optional<Favorite> findByUserIdAndParkingLotId(Long userId, Long parkingLotId);

    boolean existsByUserIdAndParkingLotId(Long userId, Long parkingLotId);

    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);

    void deleteByUserIdAndParkingLotId(Long userId, Long parkingLotId);
}