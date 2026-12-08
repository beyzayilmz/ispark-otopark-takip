package com.beyza.otopark.repository;

import com.beyza.otopark.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByUserId(Long userId);

    boolean existsByPlate(String plate);

    // Admin: kullanıcı başına araç sayısı -> [userId, adet]
    @Query("select v.user.id, count(v) from Vehicle v group by v.user.id")
    List<Object[]> countPerUser();

    // Aracı sadece sahibiyse getir: başkasının aracına erişimi engeller
    Optional<Vehicle> findByIdAndUserId(Long id, Long userId);

    // Güncellemede: bu plaka kendisi dışında başka bir araçta var mı?
    boolean existsByPlateAndIdNot(String plate, Long id);
}