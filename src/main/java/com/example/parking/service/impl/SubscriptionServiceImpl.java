package com.example.parking.service.impl;

import com.example.parking.dto.request.SubscriptionRequestDTO;
import com.example.parking.dto.response.SubscriptionResponseDTO;
import com.example.parking.entity.Subscription;
import com.example.parking.entity.SubscriptionStatus;
import com.example.parking.entity.User;
import com.example.parking.entity.Vehicle;
import com.example.parking.exception.BusinessException;
import com.example.parking.exception.ResourceNotFoundException;
import com.example.parking.mapper.SubscriptionMapper;
import com.example.parking.repository.SubscriptionRepository;
import com.example.parking.repository.UserRepository;
import com.example.parking.repository.VehicleRepository;
import com.example.parking.service.SubscriptionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final SubscriptionMapper subscriptionMapper;

    public SubscriptionServiceImpl(SubscriptionRepository subscriptionRepository,
                                   UserRepository userRepository,
                                   VehicleRepository vehicleRepository,
                                   SubscriptionMapper subscriptionMapper) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.subscriptionMapper = subscriptionMapper;
    }

    @Override
    public SubscriptionResponseDTO createSubscription(SubscriptionRequestDTO requestDTO) {
        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'id " + requestDTO.getUserId()));

        Vehicle vehicle = vehicleRepository.findById(requestDTO.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'id " + requestDTO.getVehicleId()));

        LocalDate start = requestDTO.getStartDate() != null ? requestDTO.getStartDate() : LocalDate.now();
        LocalDate end = requestDTO.getEndDate();

        if (end == null) {
            end = switch (requestDTO.getType()) {
                case JOURNALIER -> start.plusDays(1);
                case HEBDOMADAIRE -> start.plusWeeks(1);
                case MENSUEL -> start.plusMonths(1);
                case ANNUEL -> start.plusYears(1);
            };
        }

        if (end.isBefore(start)) {
            throw new BusinessException("La date de fin ne peut pas être antérieure à la date de début.");
        }

        BigDecimal price = requestDTO.getPrice();
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            price = switch (requestDTO.getType()) {
                case JOURNALIER -> new BigDecimal("75000.00");
                case HEBDOMADAIRE -> new BigDecimal("250000.00");
                case MENSUEL -> new BigDecimal("600000.00");
                case ANNUEL -> new BigDecimal("4950000.00");
            };
        }

        Subscription subscription = new Subscription(
                null, user, vehicle, requestDTO.getType(), start, end, SubscriptionStatus.ACTIF, price
        );

        Subscription saved = subscriptionRepository.save(subscription);
        return subscriptionMapper.toResponseDTO(saved);
    }

    @Override
    public SubscriptionResponseDTO updateStatus(Long id, SubscriptionStatus status) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Abonnement introuvable avec l'id " + id));

        subscription.setStatus(status);
        Subscription saved = subscriptionRepository.save(subscription);
        return subscriptionMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SubscriptionResponseDTO getSubscriptionById(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Abonnement introuvable avec l'id " + id));
        return subscriptionMapper.toResponseDTO(subscription);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SubscriptionResponseDTO> getAllSubscriptions(Pageable pageable) {
        return subscriptionRepository.findAll(pageable).map(subscriptionMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponseDTO> getActiveSubscriptionsByUser(Long userId) {
        return subscriptionRepository.findActiveSubscriptionsForUser(userId, LocalDate.now())
                .stream()
                .map(subscriptionMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isVehicleSubscribed(String registrationNumber) {
        return subscriptionRepository.findActiveSubscriptionForVehicle(registrationNumber, LocalDate.now()).isPresent();
    }
}
