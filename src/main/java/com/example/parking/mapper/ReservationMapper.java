package com.example.parking.mapper;

import com.example.parking.dto.response.ReservationResponseDTO;
import com.example.parking.entity.Reservation;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {

    public ReservationResponseDTO toResponseDTO(Reservation entity) {
        if (entity == null) return null;
        ReservationResponseDTO dto = new ReservationResponseDTO();
        dto.setId(entity.getId());
        if (entity.getUser() != null) {
            dto.setUserId(entity.getUser().getId());
            dto.setUserFullName(entity.getUser().getFullName());
            dto.setUserEmail(entity.getUser().getEmail());
        }
        if (entity.getVehicle() != null) {
            dto.setVehicleId(entity.getVehicle().getId());
            dto.setVehicleRegistrationNumber(entity.getVehicle().getRegistrationNumber());
        }
        if (entity.getSpace() != null) {
            dto.setSpaceId(entity.getSpace().getId());
            dto.setSpaceNumber(entity.getSpace().getSpaceNumber());
            dto.setSpaceZone(entity.getSpace().getZone());
        }
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
