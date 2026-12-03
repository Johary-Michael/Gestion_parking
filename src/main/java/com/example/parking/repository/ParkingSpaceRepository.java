package com.example.parking.repository;

import com.example.parking.entity.ParkingSpace;
import com.example.parking.entity.SpaceStatus;
import com.example.parking.entity.SpaceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingSpaceRepository extends JpaRepository<ParkingSpace, Long> {

    Optional<ParkingSpace> findBySpaceNumber(String spaceNumber);

    boolean existsBySpaceNumber(String spaceNumber);

    List<ParkingSpace> findByStatus(SpaceStatus status);

    Page<ParkingSpace> findByStatus(SpaceStatus status, Pageable pageable);

    List<ParkingSpace> findByZone(String zone);

    Page<ParkingSpace> findByZone(String zone, Pageable pageable);

    List<ParkingSpace> findByType(SpaceType type);

    List<ParkingSpace> findByStatusAndType(SpaceStatus status, SpaceType type);

    List<ParkingSpace> findByStatusAndZone(SpaceStatus status, String zone);

    List<ParkingSpace> findByStatusAndZoneAndType(SpaceStatus status, String zone, SpaceType type);

    long countByStatus(SpaceStatus status);

    long countByType(SpaceType type);

    long countByZone(String zone);

    @Query("SELECT DISTINCT p.zone FROM ParkingSpace p ORDER BY p.zone ASC")
    List<String> findDistinctZones();

    @Query("SELECT p FROM ParkingSpace p WHERE " +
           "(:zone IS NULL OR p.zone = :zone) AND " +
           "(:type IS NULL OR p.type = :type) AND " +
           "(:status IS NULL OR p.status = :status)")
    Page<ParkingSpace> filterSpaces(String zone, SpaceType type, SpaceStatus status, Pageable pageable);
}
