package com.example.parking.service.impl;

import com.example.parking.dto.request.VehicleRequestDTO;
import com.example.parking.dto.response.VehicleResponseDTO;
import com.example.parking.entity.User;
import com.example.parking.entity.Vehicle;
import com.example.parking.exception.ConflictException;
import com.example.parking.exception.ResourceNotFoundException;
import com.example.parking.mapper.VehicleMapper;
import com.example.parking.repository.SubscriptionRepository;
import com.example.parking.repository.UserRepository;
import com.example.parking.repository.VehicleRepository;
import com.example.parking.service.VehicleService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final VehicleMapper vehicleMapper;

    public VehicleServiceImpl(VehicleRepository vehicleRepository,
                              UserRepository userRepository,
                              SubscriptionRepository subscriptionRepository,
                              VehicleMapper vehicleMapper) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.vehicleMapper = vehicleMapper;
    }

    @Override
    public VehicleResponseDTO createVehicle(VehicleRequestDTO requestDTO) {
        String reg = requestDTO.getRegistrationNumber().toUpperCase().trim();
        if (vehicleRepository.existsByRegistrationNumber(reg)) {
            throw new ConflictException("Un véhicule avec l'immatriculation '" + reg + "' existe déjà.");
        }

        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur propriétaire introuvable avec l'id " + requestDTO.getUserId()));

        Vehicle vehicle = vehicleMapper.toEntity(requestDTO);
        vehicle.setRegistrationNumber(reg);
        vehicle.setUser(user);

        Vehicle saved = vehicleRepository.save(vehicle);
        return enrich(vehicleMapper.toResponseDTO(saved));
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponseDTO getVehicleById(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'id " + id));
        return enrich(vehicleMapper.toResponseDTO(vehicle));
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponseDTO getVehicleByRegistration(String registrationNumber) {
        Vehicle vehicle = vehicleRepository.findByRegistrationNumber(registrationNumber.toUpperCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'immatriculation " + registrationNumber));
        return enrich(vehicleMapper.toResponseDTO(vehicle));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponseDTO> getAllVehiclesList() {
        return vehicleRepository.findAll().stream()
                .map(vehicleMapper::toResponseDTO)
                .map(this::enrich)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehicleResponseDTO> getAllVehicles(Pageable pageable) {
        return vehicleRepository.findAll(pageable)
                .map(vehicleMapper::toResponseDTO)
                .map(this::enrich);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponseDTO> getVehiclesByUserId(Long userId) {
        return vehicleRepository.findByUserId(userId).stream()
                .map(vehicleMapper::toResponseDTO)
                .map(this::enrich)
                .collect(Collectors.toList());
    }

    private VehicleResponseDTO enrich(VehicleResponseDTO dto) {
        if (dto != null) {
            boolean hasSub = subscriptionRepository.findActiveSubscriptionForVehicle(
                    dto.getRegistrationNumber(), LocalDate.now()).isPresent();
            dto.setHasActiveSubscription(hasSub);
        }
        return dto;
    }
}
