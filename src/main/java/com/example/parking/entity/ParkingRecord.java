package com.example.parking.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "parking_records")
public class ParkingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "space_id", nullable = false)
    private ParkingSpace space;

    @Column(name = "entry_time", nullable = false)
    private LocalDateTime entryTime;

    @Column(name = "exit_time")
    private LocalDateTime exitTime;

    @Column(name = "expected_duration")
    private Long expectedDuration; // In minutes

    @Column(name = "actual_duration")
    private Long actualDuration; // In minutes

    @Column(precision = 10, scale = 2)
    private BigDecimal fee = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private RecordStatus status = RecordStatus.EN_COURS;

    @Column(name = "overstay_minutes")
    private Long overstayMinutes = 0L;

    @Column(name = "overstay_fee", precision = 10, scale = 2)
    private BigDecimal overstayFee = BigDecimal.ZERO;

    @Column(name = "has_active_subscription")
    private Boolean hasActiveSubscription = false;

    public ParkingRecord() {
    }

    public ParkingRecord(Long id, Vehicle vehicle, ParkingSpace space, LocalDateTime entryTime, Long expectedDuration) {
        this.id = id;
        this.vehicle = vehicle;
        this.space = space;
        this.entryTime = entryTime != null ? entryTime : LocalDateTime.now();
        this.expectedDuration = expectedDuration;
        this.status = RecordStatus.EN_COURS;
        this.fee = BigDecimal.ZERO;
        this.overstayFee = BigDecimal.ZERO;
        this.overstayMinutes = 0L;
        this.hasActiveSubscription = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public ParkingSpace getSpace() {
        return space;
    }

    public void setSpace(ParkingSpace space) {
        this.space = space;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public Long getExpectedDuration() {
        return expectedDuration;
    }

    public void setExpectedDuration(Long expectedDuration) {
        this.expectedDuration = expectedDuration;
    }

    public Long getActualDuration() {
        return actualDuration;
    }

    public void setActualDuration(Long actualDuration) {
        this.actualDuration = actualDuration;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public RecordStatus getStatus() {
        return status;
    }

    public void setStatus(RecordStatus status) {
        this.status = status;
    }

    public Long getOverstayMinutes() {
        return overstayMinutes;
    }

    public void setOverstayMinutes(Long overstayMinutes) {
        this.overstayMinutes = overstayMinutes;
    }

    public BigDecimal getOverstayFee() {
        return overstayFee;
    }

    public void setOverstayFee(BigDecimal overstayFee) {
        this.overstayFee = overstayFee;
    }

    public Boolean getHasActiveSubscription() {
        return hasActiveSubscription;
    }

    public void setHasActiveSubscription(Boolean hasActiveSubscription) {
        this.hasActiveSubscription = hasActiveSubscription;
    }
}
