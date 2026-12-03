package com.example.parking.controller.rest;

import com.example.parking.dto.request.SubscriptionRequestDTO;
import com.example.parking.dto.response.ApiResponse;
import com.example.parking.dto.response.SubscriptionResponseDTO;
import com.example.parking.entity.SubscriptionStatus;
import com.example.parking.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionRestController {

    private final SubscriptionService subscriptionService;

    public SubscriptionRestController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> createSubscription(
            @Valid @RequestBody SubscriptionRequestDTO requestDTO) {
        SubscriptionResponseDTO created = subscriptionService.createSubscription(requestDTO);
        return new ResponseEntity<>(ApiResponse.ok("Abonnement souscrit avec succès", created), HttpStatus.CREATED);
    }

    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    public ResponseEntity<ApiResponse<Page<SubscriptionResponseDTO>>> getAllSubscriptions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<SubscriptionResponseDTO> subscriptions = subscriptionService.getAllSubscriptions(pageRequest);
        return ResponseEntity.ok(ApiResponse.ok("Liste des abonnements récupérée", subscriptions));
    }

    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> getSubscriptionById(@PathVariable Long id) {
        SubscriptionResponseDTO subscription = subscriptionService.getSubscriptionById(id);
        return ResponseEntity.ok(ApiResponse.ok(subscription));
    }

    
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> updateStatus(
            @PathVariable Long id,
            @RequestParam SubscriptionStatus status) {
        SubscriptionResponseDTO updated = subscriptionService.updateStatus(id, status);
        return ResponseEntity.ok(ApiResponse.ok("Statut de l'abonnement mis à jour", updated));
    }

    
    @GetMapping("/check/{regNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    public ResponseEntity<ApiResponse<Boolean>> checkVehicleSubscription(@PathVariable String regNumber) {
        boolean active = subscriptionService.isVehicleSubscribed(regNumber);
        return ResponseEntity.ok(ApiResponse.ok("Vérification abonnement", active));
    }
}
