package com.example.parking.service;

import com.example.parking.dto.request.ParkingSpaceRequestDTO;
import com.example.parking.dto.response.ParkingSpaceResponseDTO;
import com.example.parking.entity.ParkingSpace;
import com.example.parking.entity.SpaceStatus;
import com.example.parking.entity.SpaceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ParkingSpaceService {

    ParkingSpaceResponseDTO createSpace(ParkingSpaceRequestDTO requestDTO);

    ParkingSpaceResponseDTO updateSpace(Long id, ParkingSpaceRequestDTO requestDTO);

    ParkingSpaceResponseDTO updateSpaceStatus(Long id, SpaceStatus newStatus);

    void deleteSpace(Long id);

    ParkingSpaceResponseDTO getSpaceById(Long id);

    ParkingSpaceResponseDTO getSpaceByNumber(String spaceNumber);

    List<ParkingSpaceResponseDTO> getAllSpacesList();

    Page<ParkingSpaceResponseDTO> getAllSpaces(Pageable pageable);

    Page<ParkingSpaceResponseDTO> filterSpaces(String zone, SpaceType type, SpaceStatus status, Pageable pageable);

    List<ParkingSpaceResponseDTO> getAvailableSpaces(String zone, SpaceType type);

    ParkingSpace findCompatibleSpace(SpaceType requestedType, String preferredZone);

    List<String> getAllZones();
}
