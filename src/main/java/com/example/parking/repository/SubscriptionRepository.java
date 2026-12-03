package com.example.parking.repository;

import com.example.parking.entity.Subscription;
import com.example.parking.entity.SubscriptionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByUserId(Long userId);

    Page<Subscription> findByUserId(Long userId, Pageable pageable);

    List<Subscription> findByStatus(SubscriptionStatus status);

    Page<Subscription> findByStatus(SubscriptionStatus status, Pageable pageable);

    @Query("SELECT s FROM Subscription s WHERE s.vehicle.registrationNumber = :regNumber AND s.status = 'ACTIF' AND :today BETWEEN s.startDate AND s.endDate")
    Optional<Subscription> findActiveSubscriptionForVehicle(String regNumber, LocalDate today);

    @Query("SELECT s FROM Subscription s WHERE s.user.id = :userId AND s.status = 'ACTIF' AND :today BETWEEN s.startDate AND s.endDate")
    List<Subscription> findActiveSubscriptionsForUser(Long userId, LocalDate today);

    long countByStatus(SubscriptionStatus status);
}
