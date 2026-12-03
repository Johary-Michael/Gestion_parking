package com.example.parking.service.impl;

import com.example.parking.dto.request.ParkingSpaceRequestDTO;
import com.example.parking.dto.response.ParkingSpaceResponseDTO;
import com.example.parking.entity.ParkingRecord;
import com.example.parking.entity.ParkingSpace;
import com.example.parking.entity.RecordStatus;
import com.example.parking.entity.SpaceStatus;
import com.example.parking.entity.SpaceType;
import com.example.parking.exception.ConflictException;
import com.example.parking.exception.ResourceNotFoundException;
import com.example.parking.mapper.ParkingSpaceMapper;
import com.example.parking.repository.ParkingRecordRepository;
import com.example.parking.repository.ParkingSpaceRepository;
import com.example.parking.service.ParkingSpaceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ParkingSpaceServiceImpl implements ParkingSpaceService {

    private final ParkingSpaceRepository parkingSpaceRepository;
    private final ParkingRecordRepository parkingRecordRepository;
    private final ParkingSpaceMapper parkingSpaceMapper;

    public ParkingSpaceServiceImpl(ParkingSpaceRepository parkingSpaceRepository,
                                   ParkingRecordRepository parkingRecordRepository,
                                   ParkingSpaceMapper parkingSpaceMapper) {
        this.parkingSpaceRepository = parkingSpaceRepository;
        this.parkingRecordRepository = parkingRecordRepository;
        this.parkingSpaceMapper = parkingSpaceMapper;
    }

    @Override
    public ParkingSpaceResponseDTO createSpace(ParkingSpaceRequestDTO requestDTO) {
        if (parkingSpaceRepository.existsBySpaceNumber(requestDTO.getSpaceNumber())) {
            throw new ConflictException("La place avec le numéro '" + requestDTO.getSpaceNumber() + "' existe déjà.");
        }
        ParkingSpace entity = parkingSpaceMapper.toEntity(requestDTO);
        ParkingSpace saved = parkingSpaceRepository.save(entity);
        return parkingSpaceMapper.toResponseDTO(saved);
    }

    @Override
    public ParkingSpaceResponseDTO updateSpace(Long id, ParkingSpaceRequestDTO requestDTO) {
        ParkingSpace existing = parkingSpaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Place introuvable avec l'identifiant " + id));

        if (!existing.getSpaceNumber().equals(requestDTO.getSpaceNumber())
                && parkingSpaceRepository.existsBySpaceNumber(requestDTO.getSpaceNumber())) {
            throw new ConflictException("Une place avec le numéro '" + requestDTO.getSpaceNumber() + "' existe déjà.");
        }

        parkingSpaceMapper.updateEntityFromDTO(requestDTO, existing);
        ParkingSpace updated = parkingSpaceRepository.save(existing);
        return parkingSpaceMapper.toResponseDTO(updated);
    }

    @Override
    public ParkingSpaceResponseDTO updateSpaceStatus(Long id, SpaceStatus newStatus) {
        ParkingSpace space = parkingSpaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Place introuvable avec l'identifiant " + id));
        space.setStatus(newStatus);
        ParkingSpace updated = parkingSpaceRepository.save(space);
        return parkingSpaceMapper.toResponseDTO(updated);
    }

    @Override
    public void deleteSpace(Long id) {
        if (!parkingSpaceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Place introuvable avec l'identifiant " + id);
        }
        parkingSpaceRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ParkingSpaceResponseDTO getSpaceById(Long id) {
        ParkingSpace space = parkingSpaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Place introuvable avec l'identifiant " + id));
        return enrichWithOccupant(parkingSpaceMapper.toResponseDTO(space));
    }

    @Override
    @Transactional(readOnly = true)
    public ParkingSpaceResponseDTO getSpaceByNumber(String spaceNumber) {
        ParkingSpace space = parkingSpaceRepository.findBySpaceNumber(spaceNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Place introuvable avec le numéro " + spaceNumber));
        return enrichWithOccupant(parkingSpaceMapper.toResponseDTO(space));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParkingSpaceResponseDTO> getAllSpacesList() {
        return parkingSpaceRepository.findAll().stream()
                .map(parkingSpaceMapper::toResponseDTO)
                .map(this::enrichWithOccupant)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ParkingSpaceResponseDTO> getAllSpaces(Pageable pageable) {
        return parkingSpaceRepository.findAll(pageable)
                .map(parkingSpaceMapper::toResponseDTO)
                .map(this::enrichWithOccupant);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ParkingSpaceResponseDTO> filterSpaces(String zone, SpaceType type, SpaceStatus status, Pageable pageable) {
        return parkingSpaceRepository.filterSpaces(zone, type, status, pageable)
                .map(parkingSpaceMapper::toResponseDTO)
                .map(this::enrichWithOccupant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParkingSpaceResponseDTO> getAvailableSpaces(String zone, SpaceType type) {
        List<ParkingSpace> spaces;
        if (zone != null && !zone.isBlank() && type != null) {
            spaces = parkingSpaceRepository.findByStatusAndZoneAndType(SpaceStatus.LIBRE, zone, type);
        } else if (zone != null && !zone.isBlank()) {
            spaces = parkingSpaceRepository.findByStatusAndZone(SpaceStatus.LIBRE, zone);
        } else if (type != null) {
            spaces = parkingSpaceRepository.findByStatusAndType(SpaceStatus.LIBRE, type);
        } else {
            spaces = parkingSpaceRepository.findByStatus(SpaceStatus.LIBRE);
        }
        return spaces.stream()
                .map(parkingSpaceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Automatic allocation of a compatible space with substitution rules:
     * - VIP: Search VIP in preferred zone, then VIP in any zone. Fallback to STANDARD.
     * - PMR: Search PMR in preferred zone, then PMR in any zone. Fallback to STANDARD.
     * - ABONNE: Search ABONNE in preferred zone, then ABONNE in any zone. Fallback to STANDARD.
     * - STANDARD: Search STANDARD in preferred zone, then STANDARD in any zone. Fallback to ABONNE.
     */
    @Override
    public ParkingSpace findCompatibleSpace(SpaceType requestedType, String preferredZone) {
        SpaceType type = requestedType != null ? requestedType : SpaceType.STANDARD;

        // 1. Direct match with preferred zone
        if (preferredZone != null && !preferredZone.isBlank()) {
            List<ParkingSpace> directMatch = parkingSpaceRepository.findByStatusAndZoneAndType(SpaceStatus.LIBRE, preferredZone, type);
            if (!directMatch.isEmpty()) {
                return directMatch.get(0);
            }
        }

        // 2. Direct match across all zones
        List<ParkingSpace> anyZoneDirect = parkingSpaceRepository.findByStatusAndType(SpaceStatus.LIBRE, type);
        if (!anyZoneDirect.isEmpty()) {
            return anyZoneDirect.get(0);
        }

        // 3. Substitution rules
        SpaceType fallbackType = switch (type) {
            case VIP, PMR, ABONNE -> SpaceType.STANDARD;
            case STANDARD -> SpaceType.ABONNE;
        };

        if (preferredZone != null && !preferredZone.isBlank()) {
            List<ParkingSpace> fallbackMatch = parkingSpaceRepository.findByStatusAndZoneAndType(SpaceStatus.LIBRE, preferredZone, fallbackType);
            if (!fallbackMatch.isEmpty()) {
                return fallbackMatch.get(0);
            }
        }

        List<ParkingSpace> anyZoneFallback = parkingSpaceRepository.findByStatusAndType(SpaceStatus.LIBRE, fallbackType);
        if (!anyZoneFallback.isEmpty()) {
            return anyZoneFallback.get(0);
        }

        // If STANDARD and still nothing, search any available spot that is not PMR (reserved for disabled drivers)
        List<ParkingSpace> anyFree = parkingSpaceRepository.findByStatus(SpaceStatus.LIBRE);
        return anyFree.stream()
                .filter(s -> s.getType() != SpaceType.PMR)
                .findFirst()
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllZones() {
        return parkingSpaceRepository.findDistinctZones();
    }

    private ParkingSpaceResponseDTO enrichWithOccupant(ParkingSpaceResponseDTO dto) {
        if (dto.getStatus() == SpaceStatus.OCCUPEE) {
            Optional<ParkingRecord> activeRecord = parkingRecordRepository
                    .findTopBySpaceIdAndStatusOrderByEntryTimeDesc(dto.getId(), RecordStatus.EN_COURS);
            activeRecord.ifPresent(record -> {
                if (record.getVehicle() != null) {
                    dto.setCurrentOccupantReg(record.getVehicle().getRegistrationNumber());
                }
                dto.setCurrentOccupantEntryTime(record.getEntryTime());
            });
        }
        return dto;
    }
}
