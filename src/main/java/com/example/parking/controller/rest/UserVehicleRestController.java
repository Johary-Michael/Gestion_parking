package com.example.parking.controller.rest;

import com.example.parking.dto.request.UserRequestDTO;
import com.example.parking.dto.request.VehicleRequestDTO;
import com.example.parking.dto.response.ApiResponse;
import com.example.parking.dto.response.UserResponseDTO;
import com.example.parking.dto.response.VehicleResponseDTO;
import com.example.parking.service.UserService;
import com.example.parking.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserVehicleRestController {

    private final UserService userService;
    private final VehicleService vehicleService;

    public UserVehicleRestController(UserService userService, VehicleService vehicleService) {
        this.userService = userService;
        this.vehicleService = vehicleService;
    }

    
    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponseDTO>> createUser(@Valid @RequestBody UserRequestDTO requestDTO) {
        UserResponseDTO user = userService.createUser(requestDTO);
        return new ResponseEntity<>(ApiResponse.ok("Utilisateur créé avec succès", user), HttpStatus.CREATED);
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.ok(userService.getAllUsersList()));
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getUserById(id)));
    }

    
    @PostMapping("/vehicles")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<ApiResponse<VehicleResponseDTO>> createVehicle(@Valid @RequestBody VehicleRequestDTO requestDTO) {
        VehicleResponseDTO vehicle = vehicleService.createVehicle(requestDTO);
        return new ResponseEntity<>(ApiResponse.ok("Véhicule enregistré avec succès", vehicle), HttpStatus.CREATED);
    }

    @GetMapping("/vehicles")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    public ResponseEntity<ApiResponse<List<VehicleResponseDTO>>> getAllVehicles() {
        return ResponseEntity.ok(ApiResponse.ok(vehicleService.getAllVehiclesList()));
    }

    @GetMapping("/vehicles/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<ApiResponse<VehicleResponseDTO>> getVehicleById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(vehicleService.getVehicleById(id)));
    }

    @GetMapping("/vehicles/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<ApiResponse<List<VehicleResponseDTO>>> getVehiclesByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.ok(vehicleService.getVehiclesByUserId(userId)));
    }
}
