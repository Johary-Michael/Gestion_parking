package com.example.parking.mapper;

import com.example.parking.dto.request.ParkingSpaceRequestDTO;
import com.example.parking.dto.response.ParkingSpaceResponseDTO;
import com.example.parking.entity.ParkingSpace;
import org.springframework.stereotype.Component;

@Component
public class ParkingSpaceMapper {

    public ParkingSpace toEntity(ParkingSpaceRequestDTO dto) {
        if (dto == null) return null;
        ParkingSpace entity = new ParkingSpace();
        entity.setSpaceNumber(dto.getSpaceNumber());
        entity.setZone(dto.getZone());
        entity.setType(dto.getType());
        entity.setStatus(dto.getStatus());
        entity.setHourlyRate(dto.getHourlyRate());
        return entity;
    }

    public ParkingSpaceResponseDTO toResponseDTO(ParkingSpace entity) {
        if (entity == null) return null;
        ParkingSpaceResponseDTO dto = new ParkingSpaceResponseDTO();
        dto.setId(entity.getId());
        dto.setSpaceNumber(entity.getSpaceNumber());
        dto.setZone(entity.getZone());
        dto.setType(entity.getType());
        dto.setStatus(entity.getStatus());
        dto.setHourlyRate(entity.getHourlyRate());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    public void updateEntityFromDTO(ParkingSpaceRequestDTO dto, ParkingSpace entity) {
        if (dto == null || entity == null) return;
        if (dto.getSpaceNumber() != null) entity.setSpaceNumber(dto.getSpaceNumber());
        if (dto.getZone() != null) entity.setZone(dto.getZone());
        if (dto.getType() != null) entity.setType(dto.getType());
        if (dto.getStatus() != null) entity.setStatus(dto.getStatus());
        if (dto.getHourlyRate() != null) entity.setHourlyRate(dto.getHourlyRate());
    }
}
