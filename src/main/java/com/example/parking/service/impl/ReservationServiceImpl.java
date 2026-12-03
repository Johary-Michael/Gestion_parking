package com.example.parking.service.impl;

import com.example.parking.dto.request.ReservationRequestDTO;
import com.example.parking.dto.response.ReservationResponseDTO;
import com.example.parking.entity.*;
import com.example.parking.exception.BusinessException;
import com.example.parking.exception.ConflictException;
import com.example.parking.exception.ResourceNotFoundException;
import com.example.parking.mapper.ReservationMapper;
import com.example.parking.repository.ParkingSpaceRepository;
import com.example.parking.repository.ReservationRepository;
import com.example.parking.repository.UserRepository;
import com.example.parking.repository.VehicleRepository;
import com.example.parking.service.ParkingSpaceService;
import com.example.parking.service.ReservationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingSpaceRepository parkingSpaceRepository;
    private final ParkingSpaceService parkingSpaceService;
    private final ReservationMapper reservationMapper;

    public ReservationServiceImpl(ReservationRepository reservationRepository,
                                  UserRepository userRepository,
                                  VehicleRepository vehicleRepository,
                                  ParkingSpaceRepository parkingSpaceRepository,
                                  ParkingSpaceService parkingSpaceService,
                                  ReservationMapper reservationMapper) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.parkingSpaceRepository = parkingSpaceRepository;
        this.parkingSpaceService = parkingSpaceService;
        this.reservationMapper = reservationMapper;
    }

    @Override
    public ReservationResponseDTO createReservation(ReservationRequestDTO requestDTO) {
        if (requestDTO.getStartTime().isAfter(requestDTO.getEndTime())) {
            throw new BusinessException("L'heure de début doit être antérieure à l'heure de fin.");
        }

        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'id " + requestDTO.getUserId()));

        Vehicle vehicle = vehicleRepository.findById(requestDTO.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'id " + requestDTO.getVehicleId()));

        ParkingSpace space;
        if (requestDTO.getSpaceId() != null) {
            space = parkingSpaceRepository.findById(requestDTO.getSpaceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Place introuvable avec l'id " + requestDTO.getSpaceId()));

            // Check overlap
            List<Reservation> overlaps = reservationRepository.findOverlappingReservations(
                    space.getId(), requestDTO.getStartTime(), requestDTO.getEndTime());
            if (!overlaps.isEmpty()) {
                throw new ConflictException("La place " + space.getSpaceNumber() + " est déjà réservée sur ce créneau horaire.");
            }
        } else {
            // Automatic compatible space allocation
            space = parkingSpaceService.findCompatibleSpace(SpaceType.STANDARD, requestDTO.getPreferredZone());
            if (space == null) {
                throw new BusinessException("Aucune place compatible disponible pour cette réservation.");
            }
        }

        // Mark space as RESERVEE if reservation starts soon (within 24h)
        space.setStatus(SpaceStatus.RESERVEE);
        parkingSpaceRepository.save(space);

        Reservation reservation = new Reservation(
                null, user, vehicle, space, requestDTO.getStartTime(), requestDTO.getEndTime(), ReservationStatus.EN_COURS
        );
        Reservation saved = reservationRepository.save(reservation);
        return reservationMapper.toResponseDTO(saved);
    }

    @Override
    public ReservationResponseDTO cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id " + id));

        if (reservation.getStatus() != ReservationStatus.EN_COURS) {
            throw new BusinessException("Cette réservation n'est plus en cours et ne peut pas être annulée.");
        }

        reservation.setStatus(ReservationStatus.ANNULEE);
        ParkingSpace space = reservation.getSpace();
        if (space.getStatus() == SpaceStatus.RESERVEE) {
            space.setStatus(SpaceStatus.LIBRE);
            parkingSpaceRepository.save(space);
        }

        Reservation saved = reservationRepository.save(reservation);
        return reservationMapper.toResponseDTO(saved);
    }

    @Override
    public ReservationResponseDTO completeReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id " + id));

        reservation.setStatus(ReservationStatus.TERMINEE);
        Reservation saved = reservationRepository.save(reservation);
        return reservationMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id " + id));
        return reservationMapper.toResponseDTO(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationResponseDTO> getAllReservations(Pageable pageable) {
        return reservationRepository.findAll(pageable).map(reservationMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationResponseDTO> getReservationsByStatus(ReservationStatus status, Pageable pageable) {
        return reservationRepository.findByStatus(status, pageable).map(reservationMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> getReservationsByUser(Long userId) {
        return reservationRepository.findByUserId(userId).stream()
                .map(reservationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
}
