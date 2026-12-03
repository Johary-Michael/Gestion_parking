package com.example.parking.dto.request;

import com.example.parking.entity.SpaceStatus;
import com.example.parking.entity.SpaceType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ParkingSpaceRequestDTO {

    @NotBlank(message = "Le numéro de place est obligatoire")
    @Size(min = 1, max = 50, message = "Le numéro de place doit comporter entre 1 et 50 caractères")
    private String spaceNumber;

    @NotBlank(message = "La zone est obligatoire")
    @Size(min = 1, max = 50, message = "La zone doit comporter entre 1 et 50 caractères")
    private String zone;

    @NotNull(message = "Le type de place est obligatoire (STANDARD, PMR, VIP, ABONNE)")
    private SpaceType type;

    private SpaceStatus status = SpaceStatus.LIBRE;

    @DecimalMin(value = "0.0", inclusive = true, message = "Le tarif horaire doit être positif")
    private BigDecimal hourlyRate = new BigDecimal("2.00");

    public ParkingSpaceRequestDTO() {
    }

    public ParkingSpaceRequestDTO(String spaceNumber, String zone, SpaceType type, SpaceStatus status, BigDecimal hourlyRate) {
        this.spaceNumber = spaceNumber;
        this.zone = zone;
        this.type = type;
        this.status = status;
        this.hourlyRate = hourlyRate;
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
}
