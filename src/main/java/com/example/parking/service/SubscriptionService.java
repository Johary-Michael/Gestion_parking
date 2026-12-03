package com.example.parking.service;

import com.example.parking.dto.request.SubscriptionRequestDTO;
import com.example.parking.dto.response.SubscriptionResponseDTO;
import com.example.parking.entity.SubscriptionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SubscriptionService {

    SubscriptionResponseDTO createSubscription(SubscriptionRequestDTO requestDTO);

    SubscriptionResponseDTO updateStatus(Long id, SubscriptionStatus status);

    SubscriptionResponseDTO getSubscriptionById(Long id);

    Page<SubscriptionResponseDTO> getAllSubscriptions(Pageable pageable);

    List<SubscriptionResponseDTO> getActiveSubscriptionsByUser(Long userId);

    boolean isVehicleSubscribed(String registrationNumber);
}
