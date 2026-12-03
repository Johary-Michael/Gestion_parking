package com.example.parking.mapper;

import com.example.parking.dto.request.VehicleRequestDTO;
import com.example.parking.dto.response.VehicleResponseDTO;
import com.example.parking.entity.Vehicle;
import org.springframework.stereotype.Component;

@Component
public class VehicleMapper {

    public Vehicle toEntity(VehicleRequestDTO dto) {
        if (dto == null) return null;
        Vehicle vehicle = new Vehicle();
        vehicle.setRegistrationNumber(dto.getRegistrationNumber());
        vehicle.setBrand(dto.getBrand());
        vehicle.setModel(dto.getModel());
        return vehicle;
    }

    public VehicleResponseDTO toResponseDTO(Vehicle entity) {
        if (entity == null) return null;
        VehicleResponseDTO dto = new VehicleResponseDTO();
        dto.setId(entity.getId());
        dto.setRegistrationNumber(entity.getRegistrationNumber());
        dto.setBrand(entity.getBrand());
        dto.setModel(entity.getModel());
        if (entity.getUser() != null) {
            dto.setUserId(entity.getUser().getId());
            dto.setOwnerName(entity.getUser().getFullName());
        }
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
