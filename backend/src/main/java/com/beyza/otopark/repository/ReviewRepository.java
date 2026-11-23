package com.beyza.otopark.repository;

import com.beyza.otopark.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByParkingLotIdOrderByCreatedAtDesc(Long parkingLotId);

    Optional<Review> findByUserIdAndParkingLotId(Long userId, Long parkingLotId);
}