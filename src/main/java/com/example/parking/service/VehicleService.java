package com.example.parking.service;

import com.example.parking.dto.request.VehicleRequestDTO;
import com.example.parking.dto.response.VehicleResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VehicleService {

    VehicleResponseDTO createVehicle(VehicleRequestDTO requestDTO);

    VehicleResponseDTO getVehicleById(Long id);

    VehicleResponseDTO getVehicleByRegistration(String registrationNumber);

    List<VehicleResponseDTO> getAllVehiclesList();

    Page<VehicleResponseDTO> getAllVehicles(Pageable pageable);

    List<VehicleResponseDTO> getVehiclesByUserId(Long userId);
}
