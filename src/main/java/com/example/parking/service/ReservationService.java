package com.example.parking.service;

import com.example.parking.dto.request.ReservationRequestDTO;
import com.example.parking.dto.response.ReservationResponseDTO;
import com.example.parking.entity.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ReservationService {

    ReservationResponseDTO createReservation(ReservationRequestDTO requestDTO);

    ReservationResponseDTO cancelReservation(Long id);

    ReservationResponseDTO completeReservation(Long id);

    ReservationResponseDTO getReservationById(Long id);

    Page<ReservationResponseDTO> getAllReservations(Pageable pageable);

    Page<ReservationResponseDTO> getReservationsByStatus(ReservationStatus status, Pageable pageable);

    List<ReservationResponseDTO> getReservationsByUser(Long userId);
}
