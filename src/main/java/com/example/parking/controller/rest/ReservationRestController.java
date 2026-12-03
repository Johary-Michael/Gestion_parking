package com.example.parking.controller.rest;

import com.example.parking.dto.request.ReservationRequestDTO;
import com.example.parking.dto.response.ApiResponse;
import com.example.parking.dto.response.ReservationResponseDTO;
import com.example.parking.entity.ReservationStatus;
import com.example.parking.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationRestController {

    private final ReservationService reservationService;

    public ReservationRestController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<ApiResponse<ReservationResponseDTO>> createReservation(
            @Valid @RequestBody ReservationRequestDTO requestDTO) {
        ReservationResponseDTO created = reservationService.createReservation(requestDTO);
        return new ResponseEntity<>(ApiResponse.ok("Réservation effectuée avec succès", created), HttpStatus.CREATED);
    }

    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    public ResponseEntity<ApiResponse<Page<ReservationResponseDTO>>> getAllReservations(
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startTime") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<ReservationResponseDTO> reservations = (status != null)
                ? reservationService.getReservationsByStatus(status, pageRequest)
                : reservationService.getAllReservations(pageRequest);

        return ResponseEntity.ok(ApiResponse.ok("Liste des réservations récupérée", reservations));
    }

    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    public ResponseEntity<ApiResponse<ReservationResponseDTO>> getReservationById(@PathVariable Long id) {
        ReservationResponseDTO reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(ApiResponse.ok(reservation));
    }

    
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<ApiResponse<ReservationResponseDTO>> cancelReservation(@PathVariable Long id) {
        ReservationResponseDTO cancelled = reservationService.cancelReservation(id);
        return ResponseEntity.ok(ApiResponse.ok("Réservation annulée avec succès", cancelled));
    }

    
    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
    public ResponseEntity<ApiResponse<ReservationResponseDTO>> completeReservation(@PathVariable Long id) {
        ReservationResponseDTO completed = reservationService.completeReservation(id);
        return ResponseEntity.ok(ApiResponse.ok("Réservation clôturée avec succès", completed));
    }
}
