package com.example.parking.repository;

import com.example.parking.entity.Reservation;
import com.example.parking.entity.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserId(Long userId);

    Page<Reservation> findByUserId(Long userId, Pageable pageable);

    List<Reservation> findByStatus(ReservationStatus status);

    Page<Reservation> findByStatus(ReservationStatus status, Pageable pageable);

    List<Reservation> findBySpaceId(Long spaceId);

    @Query("SELECT r FROM Reservation r WHERE r.vehicle.registrationNumber = :regNumber AND r.status = 'EN_COURS' AND :time BETWEEN r.startTime AND r.endTime")
    Optional<Reservation> findActiveReservationForVehicle(String regNumber, LocalDateTime time);

    @Query("SELECT r FROM Reservation r WHERE r.space.id = :spaceId AND r.status = 'EN_COURS' AND ((r.startTime <= :endTime AND r.endTime >= :startTime))")
    List<Reservation> findOverlappingReservations(Long spaceId, LocalDateTime startTime, LocalDateTime endTime);

    long countByStatus(ReservationStatus status);
}
