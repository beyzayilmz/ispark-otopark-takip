package com.beyza.otopark.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "occupancy_history",
        indexes = @Index(name = "idx_occupancy_lot_time",
                columnList = "parking_lot_id, recorded_at"))
public class OccupancyHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parking_lot_id", nullable = false)
    private ParkingLot parkingLot;

    @Column(name = "empty_capacity", nullable = false)
    private Integer emptyCapacity;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    public OccupancyHistory() {
    }

    public OccupancyHistory(ParkingLot parkingLot, Integer emptyCapacity, LocalDateTime recordedAt) {
        this.parkingLot = parkingLot;
        this.emptyCapacity = emptyCapacity;
        this.recordedAt = recordedAt;
    }

    public Long getId() {
        return id;
    }

    public ParkingLot getParkingLot() {
        return parkingLot;
    }

    public Integer getEmptyCapacity() {
        return emptyCapacity;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setParkingLot(ParkingLot parkingLot) {
        this.parkingLot = parkingLot;
    }

    public void setEmptyCapacity(Integer emptyCapacity) {
        this.emptyCapacity = emptyCapacity;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}