package com.example.parking.service.impl;

import com.example.parking.dto.request.ParkingEntryRequestDTO;
import com.example.parking.dto.request.ParkingExitRequestDTO;
import com.example.parking.dto.response.ParkingRecordResponseDTO;
import com.example.parking.entity.*;
import com.example.parking.exception.BusinessException;
import com.example.parking.exception.ConflictException;
import com.example.parking.exception.ResourceNotFoundException;
import com.example.parking.mapper.ParkingRecordMapper;
import com.example.parking.repository.*;
import com.example.parking.service.ParkingRecordService;
import com.example.parking.service.ParkingSpaceService;
import com.example.parking.service.SubscriptionService;
import com.example.parking.util.PricingCalculator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ParkingRecordServiceImpl implements ParkingRecordService {

    private static final Logger log = LoggerFactory.getLogger(ParkingRecordServiceImpl.class);

    private final ParkingRecordRepository parkingRecordRepository;
    private final ParkingSpaceRepository parkingSpaceRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final ParkingSpaceService parkingSpaceService;
    private final SubscriptionService subscriptionService;
    private final ParkingRecordMapper parkingRecordMapper;
    private final PricingCalculator pricingCalculator;

    public ParkingRecordServiceImpl(ParkingRecordRepository parkingRecordRepository,
                                  ParkingSpaceRepository parkingSpaceRepository,
                                  VehicleRepository vehicleRepository,
                                  UserRepository userRepository,
                                  ReservationRepository reservationRepository,
                                  ParkingSpaceService parkingSpaceService,
                                  SubscriptionService subscriptionService,
                                  ParkingRecordMapper parkingRecordMapper,
                                  PricingCalculator pricingCalculator) {
        this.parkingRecordRepository = parkingRecordRepository;
        this.parkingSpaceRepository = parkingSpaceRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.parkingSpaceService = parkingSpaceService;
        this.subscriptionService = subscriptionService;
        this.parkingRecordMapper = parkingRecordMapper;
        this.pricingCalculator = pricingCalculator;
    }

    @Override
    public ParkingRecordResponseDTO registerEntry(ParkingEntryRequestDTO requestDTO) {
        String regNumber = requestDTO.getRegistrationNumber().toUpperCase().trim();

        // 1. Check if vehicle is already currently in the parking
        Optional<ParkingRecord> active = parkingRecordRepository
                .findTopByVehicleRegistrationNumberAndStatusOrderByEntryTimeDesc(regNumber, RecordStatus.EN_COURS);
        if (active.isPresent()) {
            throw new ConflictException("Le véhicule " + regNumber + " est déjà présent dans le parking (Place "
                    + active.get().getSpace().getSpaceNumber() + ").");
        }

        // 2. Find or register vehicle
        Vehicle vehicle = vehicleRepository.findByRegistrationNumber(regNumber)
                .orElseGet(() -> {
                    Vehicle newVehicle = new Vehicle();
                    newVehicle.setRegistrationNumber(regNumber);
                    newVehicle.setBrand(requestDTO.getBrand() != null ? requestDTO.getBrand() : "Inconnu");
                    newVehicle.setModel(requestDTO.getModel() != null ? requestDTO.getModel() : "Inconnu");
                    if (requestDTO.getUserId() != null) {
                        userRepository.findById(requestDTO.getUserId()).ifPresent(newVehicle::setUser);
                    }
                    return vehicleRepository.save(newVehicle);
                });

        // 3. Check active subscription
        boolean hasActiveSub = subscriptionService.isVehicleSubscribed(regNumber);

        // 4. Check active reservation
        Optional<Reservation> activeReservation = reservationRepository
                .findActiveReservationForVehicle(regNumber, LocalDateTime.now());

        ParkingSpace allocatedSpace;
        if (activeReservation.isPresent()) {
            allocatedSpace = activeReservation.get().getSpace();
            log.info("Véhicule {} utilise sa réservation sur la place {}", regNumber, allocatedSpace.getSpaceNumber());
        } else if (requestDTO.getSpaceNumber() != null && !requestDTO.getSpaceNumber().isBlank()) {
            allocatedSpace = parkingSpaceRepository.findBySpaceNumber(requestDTO.getSpaceNumber().trim())
                    .orElseThrow(() -> new ResourceNotFoundException("Place introuvable: " + requestDTO.getSpaceNumber()));
            if (allocatedSpace.getStatus() != SpaceStatus.LIBRE) {
                throw new ConflictException("La place " + allocatedSpace.getSpaceNumber() + " n'est pas libre (Statut: " + allocatedSpace.getStatus() + ").");
            }
        } else {
            // Automatic allocation with priority & substitution rules
            SpaceType typeToSearch = hasActiveSub ? SpaceType.ABONNE : requestDTO.getSpaceType();
            allocatedSpace = parkingSpaceService.findCompatibleSpace(typeToSearch, requestDTO.getPreferredZone());
            if (allocatedSpace == null) {
                throw new BusinessException("Aucune place compatible disponible actuellement dans le parking.");
            }
        }

        // 5. Update space status to OCCUPEE
        allocatedSpace.setStatus(SpaceStatus.OCCUPEE);
        parkingSpaceRepository.save(allocatedSpace);

        // 6. Create Parking Record
        ParkingRecord record = new ParkingRecord(
                null,
                vehicle,
                allocatedSpace,
                LocalDateTime.now(),
                requestDTO.getExpectedDurationMinutes() != null ? requestDTO.getExpectedDurationMinutes() : 120L
        );
        record.setHasActiveSubscription(hasActiveSub);
        record.setStatus(RecordStatus.EN_COURS);

        ParkingRecord saved = parkingRecordRepository.save(record);
        log.info("Entrée enregistrée pour le véhicule {} sur la place {}", regNumber, allocatedSpace.getSpaceNumber());

        return parkingRecordMapper.toResponseDTO(saved);
    }

    @Override
    public ParkingRecordResponseDTO registerExit(ParkingExitRequestDTO requestDTO) {
        String identifier = requestDTO.getIdentifier().trim();

        // Try by vehicle registration number first
        Optional<ParkingRecord> recordOpt = parkingRecordRepository
                .findTopByVehicleRegistrationNumberAndStatusOrderByEntryTimeDesc(identifier.toUpperCase(), RecordStatus.EN_COURS);

        if (recordOpt.isEmpty()) {
            // Also check for EN_DEPASSEMENT status
            recordOpt = parkingRecordRepository
                    .findTopByVehicleRegistrationNumberAndStatusOrderByEntryTimeDesc(identifier.toUpperCase(), RecordStatus.EN_DEPASSEMENT);
        }

        // If not found, try by space number
        if (recordOpt.isEmpty()) {
            Optional<ParkingSpace> spaceOpt = parkingSpaceRepository.findBySpaceNumber(identifier);
            if (spaceOpt.isPresent()) {
                recordOpt = parkingRecordRepository
                        .findTopBySpaceIdAndStatusOrderByEntryTimeDesc(spaceOpt.get().getId(), RecordStatus.EN_COURS);
                if (recordOpt.isEmpty()) {
                    recordOpt = parkingRecordRepository
                            .findTopBySpaceIdAndStatusOrderByEntryTimeDesc(spaceOpt.get().getId(), RecordStatus.EN_DEPASSEMENT);
                }
            }
        }

        ParkingRecord record = recordOpt.orElseThrow(() ->
                new ResourceNotFoundException("Aucune session de stationnement active trouvée pour l'identifiant: " + identifier));

        LocalDateTime exitTime = LocalDateTime.now();
        record.setExitTime(exitTime);

        long actualDuration = Math.max(1, Duration.between(record.getEntryTime(), exitTime).toMinutes());
        record.setActualDuration(actualDuration);

        // Calculate fee with pricing engine
        PricingCalculator.PricingResult result = pricingCalculator.calculate(
                record.getSpace(),
                record.getEntryTime(),
                exitTime,
                record.getExpectedDuration(),
                Boolean.TRUE.equals(record.getHasActiveSubscription())
        );

        record.setFee(result.getTotalFee());
        record.setOverstayMinutes(result.getOverstayMinutes());
        record.setOverstayFee(result.getOverstayFee());
        record.setStatus(RecordStatus.TERMINE);

        // Release parking space (from OCCUPEE to LIBRE)
        ParkingSpace space = record.getSpace();
        space.setStatus(SpaceStatus.LIBRE);
        parkingSpaceRepository.save(space);

        // Also check if any reservation is now completed for this vehicle
        reservationRepository.findActiveReservationForVehicle(record.getVehicle().getRegistrationNumber(), LocalDateTime.now())
                .ifPresent(res -> {
                    res.setStatus(ReservationStatus.TERMINEE);
                    reservationRepository.save(res);
                });

        ParkingRecord saved = parkingRecordRepository.save(record);
        log.info("Sortie enregistrée pour le véhicule {} de la place {}. Durée: {} min, Tarif: {} Ar",
                record.getVehicle().getRegistrationNumber(), space.getSpaceNumber(), actualDuration, saved.getFee());

        return parkingRecordMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ParkingRecordResponseDTO getRecordById(Long id) {
        ParkingRecord record = parkingRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enregistrement introuvable avec l'id " + id));
        return parkingRecordMapper.toResponseDTO(record);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParkingRecordResponseDTO> getActiveRecords() {
        return parkingRecordRepository.findAllActiveRecords().stream()
                .map(parkingRecordMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ParkingRecordResponseDTO> getAllRecords(Pageable pageable) {
        return parkingRecordRepository.findAll(pageable).map(parkingRecordMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public ParkingRecordResponseDTO previewExitFee(Long recordId) {
        ParkingRecord record = parkingRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Enregistrement introuvable avec l'id " + recordId));

        LocalDateTime now = LocalDateTime.now();
        long actualMinutes = Math.max(1, Duration.between(record.getEntryTime(), now).toMinutes());

        PricingCalculator.PricingResult result = pricingCalculator.calculate(
                record.getSpace(),
                record.getEntryTime(),
                now,
                record.getExpectedDuration(),
                Boolean.TRUE.equals(record.getHasActiveSubscription())
        );

        ParkingRecordResponseDTO dto = parkingRecordMapper.toResponseDTO(record);
        dto.setExitTime(now);
        dto.setActualDuration(actualMinutes);
        dto.setFee(result.getTotalFee());
        dto.setOverstayMinutes(result.getOverstayMinutes());
        dto.setOverstayFee(result.getOverstayFee());
        return dto;
    }

    /**
     * Periodic scheduled task to detect and tag vehicles with overstay
     */
    @Override
    @Scheduled(fixedRate = 60000) // Every minute
    public void checkAndUpdateOverdueRecords() {
        List<ParkingRecord> activeRecords = parkingRecordRepository.findAllActiveRecords();
        LocalDateTime now = LocalDateTime.now();

        for (ParkingRecord record : activeRecords) {
            if (record.getExpectedDuration() != null) {
                long durationSoFar = Duration.between(record.getEntryTime(), now).toMinutes();
                if (durationSoFar > record.getExpectedDuration() && record.getStatus() == RecordStatus.EN_COURS) {
                    record.setStatus(RecordStatus.EN_DEPASSEMENT);
                    parkingRecordRepository.save(record);
                    log.warn("Véhicule {} sur la place {} est en dépassement horaire ! (Durée prévue: {}m, Actuelle: {}m)",
                            record.getVehicle().getRegistrationNumber(), record.getSpace().getSpaceNumber(),
                            record.getExpectedDuration(), durationSoFar);
                }
            }
        }
    }
}
