package com.example.parking.dto.response;

import com.example.parking.entity.SpaceStatus;
import com.example.parking.entity.SpaceType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ParkingSpaceResponseDTO {

    private Long id;
    private String spaceNumber;
    private String zone;
    private SpaceType type;
    private SpaceStatus status;
    private BigDecimal hourlyRate;
    private LocalDateTime createdAt;
    private String currentOccupantReg;
    private LocalDateTime currentOccupantEntryTime;

    public ParkingSpaceResponseDTO() {
    }

    public ParkingSpaceResponseDTO(Long id, String spaceNumber, String zone, SpaceType type, SpaceStatus status, BigDecimal hourlyRate) {
        this.id = id;
        this.spaceNumber = spaceNumber;
        this.zone = zone;
        this.type = type;
        this.status = status;
        this.hourlyRate = hourlyRate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSpaceNumber() {
        return spaceNumber;
    }

    public void setSpaceNumber(String spaceNumber) {
        this.spaceNumber = spaceNumber;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public SpaceType getType() {
        return type;
    }

    public void setType(SpaceType type) {
        this.type = type;
    }

    public SpaceStatus getStatus() {
        return status;
    }

    public void setStatus(SpaceStatus status) {
        this.status = status;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getCurrentOccupantReg() {
        return currentOccupantReg;
    }

    public void setCurrentOccupantReg(String currentOccupantReg) {
        this.currentOccupantReg = currentOccupantReg;
    }

    public LocalDateTime getCurrentOccupantEntryTime() {
        return currentOccupantEntryTime;
    }

    public void setCurrentOccupantEntryTime(LocalDateTime currentOccupantEntryTime) {
        this.currentOccupantEntryTime = currentOccupantEntryTime;
    }
}
