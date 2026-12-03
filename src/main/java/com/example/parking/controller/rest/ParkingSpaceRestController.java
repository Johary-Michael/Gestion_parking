package com.example.parking.controller.rest;

import com.example.parking.dto.request.ParkingSpaceRequestDTO;
import com.example.parking.dto.response.ApiResponse;
import com.example.parking.dto.response.ParkingSpaceResponseDTO;
import com.example.parking.entity.SpaceStatus;
import com.example.parking.entity.SpaceType;
import com.example.parking.service.ParkingSpaceService;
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
@RequestMapping("/api/parking/spaces")
public class ParkingSpaceRestController {

    private final ParkingSpaceService parkingSpaceService;

    public ParkingSpaceRestController(ParkingSpaceService parkingSpaceService) {
        this.parkingSpaceService = parkingSpaceService;
    }

    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ParkingSpaceResponseDTO>> createSpace(
            @Valid @RequestBody ParkingSpaceRequestDTO requestDTO) {
        ParkingSpaceResponseDTO created = parkingSpaceService.createSpace(requestDTO);
        return new ResponseEntity<>(ApiResponse.ok("Place de parking créée avec succès", created), HttpStatus.CREATED);
    }

    
    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    public ResponseEntity<ApiResponse<List<ParkingSpaceResponseDTO>>> getAvailableSpaces(
            @RequestParam(required = false) String zone,
            @RequestParam(required = false) SpaceType type) {
        List<ParkingSpaceResponseDTO> spaces = parkingSpaceService.getAvailableSpaces(zone, type);
        return ResponseEntity.ok(ApiResponse.ok("Places disponibles récupérées avec succès", spaces));
    }

    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    public ResponseEntity<ApiResponse<Page<ParkingSpaceResponseDTO>>> getAllSpaces(
            @RequestParam(required = false) String zone,
            @RequestParam(required = false) SpaceType type,
            @RequestParam(required = false) SpaceStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "spaceNumber") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<ParkingSpaceResponseDTO> spaces = parkingSpaceService.filterSpaces(zone, type, status, pageRequest);
        return ResponseEntity.ok(ApiResponse.ok("Liste des places récupérée avec succès", spaces));
    }

    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    public ResponseEntity<ApiResponse<ParkingSpaceResponseDTO>> getSpaceById(@PathVariable Long id) {
        ParkingSpaceResponseDTO space = parkingSpaceService.getSpaceById(id);
        return ResponseEntity.ok(ApiResponse.ok(space));
    }

    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ParkingSpaceResponseDTO>> updateSpace(
            @PathVariable Long id,
            @Valid @RequestBody ParkingSpaceRequestDTO requestDTO) {
        ParkingSpaceResponseDTO updated = parkingSpaceService.updateSpace(id, requestDTO);
        return ResponseEntity.ok(ApiResponse.ok("Place de parking mise à jour avec succès", updated));
    }

    
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
    public ResponseEntity<ApiResponse<ParkingSpaceResponseDTO>> updateStatus(
            @PathVariable Long id,
            @RequestParam SpaceStatus status) {
        ParkingSpaceResponseDTO updated = parkingSpaceService.updateSpaceStatus(id, status);
        return ResponseEntity.ok(ApiResponse.ok("Statut de la place modifié avec succès", updated));
    }

    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSpace(@PathVariable Long id) {
        parkingSpaceService.deleteSpace(id);
        return ResponseEntity.ok(ApiResponse.ok("Place de parking supprimée avec succès", null));
    }
}
