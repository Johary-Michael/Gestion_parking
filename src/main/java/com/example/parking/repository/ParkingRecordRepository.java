package com.example.parking.repository;

import com.example.parking.entity.ParkingRecord;
import com.example.parking.entity.RecordStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingRecordRepository extends JpaRepository<ParkingRecord, Long> {

    Optional<ParkingRecord> findTopByVehicleRegistrationNumberAndStatusOrderByEntryTimeDesc(String regNumber, RecordStatus status);

    Optional<ParkingRecord> findTopBySpaceIdAndStatusOrderByEntryTimeDesc(Long spaceId, RecordStatus status);

    List<ParkingRecord> findByStatus(RecordStatus status);

    Page<ParkingRecord> findByStatus(RecordStatus status, Pageable pageable);

    Page<ParkingRecord> findByVehicleRegistrationNumber(String regNumber, Pageable pageable);

    @Query("SELECT r FROM ParkingRecord r WHERE r.status = 'EN_COURS' ORDER BY r.entryTime DESC")
    List<ParkingRecord> findAllActiveRecords();

    @Query("SELECT COALESCE(SUM(r.fee), 0) FROM ParkingRecord r WHERE r.status = 'TERMINE'")
    BigDecimal sumTotalRevenue();

    @Query("SELECT COALESCE(SUM(r.fee), 0) FROM ParkingRecord r WHERE r.status = 'TERMINE' AND r.exitTime >= :startOfDay")
    BigDecimal sumTodayRevenue(LocalDateTime startOfDay);

    @Query("SELECT r.space.zone, COALESCE(SUM(r.fee), 0) FROM ParkingRecord r WHERE r.status = 'TERMINE' GROUP BY r.space.zone")
    List<Object[]> sumRevenueByZone();

    @Query("SELECT r FROM ParkingRecord r ORDER BY r.entryTime DESC")
    List<ParkingRecord> findRecentRecords(Pageable pageable);

    long countByStatus(RecordStatus status);
}
