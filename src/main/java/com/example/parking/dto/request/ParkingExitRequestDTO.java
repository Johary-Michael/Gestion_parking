package com.example.parking.dto.request;

import jakarta.validation.constraints.NotBlank;

public class ParkingExitRequestDTO {

    @NotBlank(message = "Le numéro d'immatriculation ou le numéro de place est obligatoire")
    private String identifier; // Either registrationNumber or spaceNumber

    public ParkingExitRequestDTO() {
    }

    public ParkingExitRequestDTO(String identifier) {
        this.identifier = identifier;
    }

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }
}
