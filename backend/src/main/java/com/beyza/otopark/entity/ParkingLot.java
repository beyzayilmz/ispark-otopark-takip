package com.beyza.otopark.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "parking_lots")
public class ParkingLot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ispark_id", nullable = false, unique = true)
    private Integer isparkId;

    @Column(nullable = false, length = 150)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id")
    private District district;

    @Column(name = "lot_type", length = 60)
    private String lotType;

    private Double latitude;
    private Double longitude;
    private Integer capacity;

    @Column(name = "empty_capacity")
    private Integer emptyCapacity;

    @Column(name = "work_hours", length = 60)
    private String workHours;

    @Column(name = "free_time")
    private Integer freeTime;

    @Column(name = "monthly_fee", precision = 10, scale = 2)
    private BigDecimal monthlyFee;

    @Column(name = "is_open")
    private Boolean open;

    @Column(name = "last_synced_at")
    private LocalDateTime lastSyncedAt;

    public ParkingLot() {
    }

    public Long getId() {
        return id;
    }

    public Integer getIsparkId() {
        return isparkId;
    }

    public String getName() {
        return name;
    }

    public District getDistrict() {
        return district;
    }

    public String getLotType() {
        return lotType;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public Integer getEmptyCapacity() {
        return emptyCapacity;
    }

    public String getWorkHours() {
        return workHours;
    }

    public Integer getFreeTime() {
        return freeTime;
    }

    public BigDecimal getMonthlyFee() {
        return monthlyFee;
    }

    public Boolean getOpen() {
        return open;
    }

    public LocalDateTime getLastSyncedAt() {
        return lastSyncedAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setIsparkId(Integer isparkId) {
        this.isparkId = isparkId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDistrict(District district) {
        this.district = district;
    }

    public void setLotType(String lotType) {
        this.lotType = lotType;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public void setEmptyCapacity(Integer emptyCapacity) {
        this.emptyCapacity = emptyCapacity;
    }

    public void setWorkHours(String workHours) {
        this.workHours = workHours;
    }

    public void setFreeTime(Integer freeTime) {
        this.freeTime = freeTime;
    }

    public void setMonthlyFee(BigDecimal monthlyFee) {
        this.monthlyFee = monthlyFee;
    }

    public void setOpen(Boolean open) {
        this.open = open;
    }

    public void setLastSyncedAt(LocalDateTime lastSyncedAt) {
        this.lastSyncedAt = lastSyncedAt;
    }
}