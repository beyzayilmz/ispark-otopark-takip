package com.beyza.otopark.repository;

import com.beyza.otopark.dto.DistrictSummary;
import com.beyza.otopark.entity.ParkingLot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ParkingLotRepository extends JpaRepository<ParkingLot, Long> {

    Optional<ParkingLot> findByIsparkId(Integer isparkId);

    List<ParkingLot> findByDistrictId(Long districtId);

    List<ParkingLot> findByNameContainingIgnoreCase(String name);

    @Query("select max(p.lastSyncedAt) from ParkingLot p")
    LocalDateTime findLastSyncTime();

    @Query("""
            select new com.beyza.otopark.dto.DistrictSummary(
                d.id, d.name, count(p), coalesce(sum(p.emptyCapacity), 0L), coalesce(sum(p.capacity), 0L))
            from ParkingLot p join p.district d
            group by d.id, d.name
            order by d.name
            """)
    List<DistrictSummary> summarizeByDistrict();

    @Query("""
            select p from ParkingLot p left join fetch p.district d
            where (:district is null or d.name = :district)
              and (:type is null or p.lotType like concat('%', :type, '%'))
              and (:onlyAvailable = false or p.emptyCapacity > 0)
            order by p.emptyCapacity desc
            """)
    List<ParkingLot> search(@Param("district") String district,
                            @Param("type") String type,
                            @Param("onlyAvailable") boolean onlyAvailable);

    @Query("select p from ParkingLot p left join fetch p.district where p.id = :id")
    Optional<ParkingLot> findWithDistrictById(@Param("id") Long id);
}
