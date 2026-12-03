package com.example.parking.controller.rest;

import com.example.parking.dto.request.ParkingEntryRequestDTO;
import com.example.parking.dto.request.ParkingExitRequestDTO;
import com.example.parking.dto.response.ApiResponse;
import com.example.parking.dto.response.OccupancyStatsDTO;
import com.example.parking.dto.response.ParkingRecordResponseDTO;
import com.example.parking.dto.response.RevenueStatsDTO;
import com.example.parking.service.ParkingRecordService;
import com.example.parking.service.StatisticsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parking")
public class ParkingRecordRestController {

    private final ParkingRecordService parkingRecordService;
    private final StatisticsService statisticsService;

    public ParkingRecordRestController(ParkingRecordService parkingRecordService,StatisticsService statisticsService) {
        this.parkingRecordService = parkingRecordService;
        this.statisticsService = statisticsService;
    }

    
    @PostMapping("/entries")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<ParkingRecordResponseDTO>> registerEntry(
            @Valid @RequestBody ParkingEntryRequestDTO requestDTO) {
        ParkingRecordResponseDTO record = parkingRecordService.registerEntry(requestDTO);
        return new ResponseEntity<>(ApiResponse.ok("Entrée du véhicule validée avec succès", record), HttpStatus.CREATED);
    }

    
    @PostMapping("/exits")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<ParkingRecordResponseDTO>> registerExit(
            @Valid @RequestBody ParkingExitRequestDTO requestDTO) {
        ParkingRecordResponseDTO record = parkingRecordService.registerExit(requestDTO);
        return ResponseEntity.ok(ApiResponse.ok("Sortie du véhicule validée. Facture calculée avec succès.", record));
    }

    
    @GetMapping("/occupancy")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    public ResponseEntity<ApiResponse<OccupancyStatsDTO>> getOccupancy() {
        OccupancyStatsDTO occupancy = statisticsService.getOccupancyStats();
        return ResponseEntity.ok(ApiResponse.ok("Statistiques d'occupation récupérées", occupancy));
    }

    
    @GetMapping("/revenue")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<RevenueStatsDTO>> getRevenue() {
        RevenueStatsDTO revenue = statisticsService.getRevenueStats();
        return ResponseEntity.ok(ApiResponse.ok("Statistiques de revenus récupérées", revenue));
    }

    
    @GetMapping("/records/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
    public ResponseEntity<ApiResponse<List<ParkingRecordResponseDTO>>> getActiveRecords() {
        List<ParkingRecordResponseDTO> active = parkingRecordService.getActiveRecords();
        return ResponseEntity.ok(ApiResponse.ok("Sessions actives récupérées", active));
    }

    
    @GetMapping("/records")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
    public ResponseEntity<ApiResponse<Page<ParkingRecordResponseDTO>>> getAllRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "entryTime") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<ParkingRecordResponseDTO> records = parkingRecordService.getAllRecords(pageRequest);
        return ResponseEntity.ok(ApiResponse.ok("Historique des mouvements récupéré", records));
    }

    
    @GetMapping("/records/{id}/preview")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
    public ResponseEntity<ApiResponse<ParkingRecordResponseDTO>> previewExitFee(@PathVariable Long id) {
        ParkingRecordResponseDTO preview = parkingRecordService.previewExitFee(id);
        return ResponseEntity.ok(ApiResponse.ok("Aperçu de la facture calculé", preview));
    }
}
