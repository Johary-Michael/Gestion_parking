package com.example.parking.mapper;

import com.example.parking.dto.response.SubscriptionResponseDTO;
import com.example.parking.entity.Subscription;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionMapper {

    public SubscriptionResponseDTO toResponseDTO(Subscription entity) {
        if (entity == null) return null;
        SubscriptionResponseDTO dto = new SubscriptionResponseDTO();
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
        dto.setType(entity.getType());
        dto.setStartDate(entity.getStartDate());
        dto.setEndDate(entity.getEndDate());
        dto.setStatus(entity.getStatus());
        dto.setPrice(entity.getPrice());
        dto.setValidNow(entity.isCurrentlyValid());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
