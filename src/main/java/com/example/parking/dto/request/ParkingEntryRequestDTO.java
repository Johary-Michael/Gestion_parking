package com.example.parking.dto.request;

import com.example.parking.entity.SpaceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class ParkingEntryRequestDTO {

    @NotBlank(message = "Le numéro d'immatriculation est obligatoire")
    @Size(min = 2, max = 50, message = "L'immatriculation doit comporter entre 2 et 50 caractères")
    private String registrationNumber;

    // Optional: brand and model if vehicle is new
    private String brand;
    private String model;

    // Optional: preferred zone or specific space number
    private String preferredZone;
    private String spaceNumber;

    // Optional: preferred space type (STANDARD, PMR, VIP, ABONNE)
    private SpaceType spaceType;

    // Expected duration in minutes (e.g., 120 minutes = 2 hours)
    @Positive(message = "La durée prévue doit être supérieure à 0 minutes")
    private Long expectedDurationMinutes = 120L;

    private Long userId;

    public ParkingEntryRequestDTO() {
    }

    public ParkingEntryRequestDTO(String registrationNumber, String preferredZone, SpaceType spaceType, Long expectedDurationMinutes) {
        this.registrationNumber = registrationNumber;
        this.preferredZone = preferredZone;
        this.spaceType = spaceType;
        this.expectedDurationMinutes = expectedDurationMinutes;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getPreferredZone() {
        return preferredZone;
    }

    public void setPreferredZone(String preferredZone) {
        this.preferredZone = preferredZone;
    }

    public String getSpaceNumber() {
        return spaceNumber;
    }

    public void setSpaceNumber(String spaceNumber) {
        this.spaceNumber = spaceNumber;
    }

    public SpaceType getSpaceType() {
        return spaceType;
    }

    public void setSpaceType(SpaceType spaceType) {
        this.spaceType = spaceType;
    }

    public Long getExpectedDurationMinutes() {
        return expectedDurationMinutes;
    }

    public void setExpectedDurationMinutes(Long expectedDurationMinutes) {
        this.expectedDurationMinutes = expectedDurationMinutes;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
