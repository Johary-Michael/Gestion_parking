package com.example.parking.mapper;

import com.example.parking.dto.response.ParkingRecordResponseDTO;
import com.example.parking.entity.ParkingRecord;
import com.example.parking.util.DateUtils;
import org.springframework.stereotype.Component;

@Component
public class ParkingRecordMapper {

    public ParkingRecordResponseDTO toResponseDTO(ParkingRecord entity) {
        if (entity == null) return null;
        ParkingRecordResponseDTO dto = new ParkingRecordResponseDTO();
        dto.setId(entity.getId());
        if (entity.getVehicle() != null) {
            dto.setVehicleId(entity.getVehicle().getId());
            dto.setRegistrationNumber(entity.getVehicle().getRegistrationNumber());
            dto.setVehicleBrand(entity.getVehicle().getBrand());
            dto.setVehicleModel(entity.getVehicle().getModel());
        }
        if (entity.getSpace() != null) {
            dto.setSpaceId(entity.getSpace().getId());
            dto.setSpaceNumber(entity.getSpace().getSpaceNumber());
            dto.setSpaceZone(entity.getSpace().getZone());
        }
        dto.setEntryTime(entity.getEntryTime());
        dto.setExitTime(entity.getExitTime());
        dto.setExpectedDuration(entity.getExpectedDuration());
        dto.setActualDuration(entity.getActualDuration());
        dto.setFee(entity.getFee());
        dto.setStatus(entity.getStatus());
        dto.setOverstayMinutes(entity.getOverstayMinutes());
        dto.setOverstayFee(entity.getOverstayFee());
        dto.setHasActiveSubscription(entity.getHasActiveSubscription());

        Long durationToFormat = entity.getActualDuration() != null
                ? entity.getActualDuration()
                : DateUtils.minutesBetween(entity.getEntryTime(), java.time.LocalDateTime.now());
        dto.setFormattedDuration(DateUtils.formatDuration(durationToFormat));

        return dto;
    }
}
