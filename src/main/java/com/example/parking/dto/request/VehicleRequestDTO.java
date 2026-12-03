package com.example.parking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class VehicleRequestDTO {

    @NotBlank(message = "Le numéro d'immatriculation est obligatoire")
    @Size(min = 2, max = 50, message = "L'immatriculation doit comporter entre 2 et 50 caractères")
    private String registrationNumber;

    @Size(max = 50, message = "La marque ne doit pas dépasser 50 caractères")
    private String brand;

    @Size(max = 50, message = "Le modèle ne doit pas dépasser 50 caractères")
    private String model;

    @NotNull(message = "L'ID de l'utilisateur propriétaire est obligatoire")
    private Long userId;

    public VehicleRequestDTO() {
    }

    public VehicleRequestDTO(String registrationNumber, String brand, String model, Long userId) {
        this.registrationNumber = registrationNumber;
        this.brand = brand;
        this.model = model;
        this.userId = userId;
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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
