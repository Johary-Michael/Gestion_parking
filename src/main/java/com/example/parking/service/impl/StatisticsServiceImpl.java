package com.example.parking.service.impl;

import com.example.parking.dto.response.OccupancyStatsDTO;
import com.example.parking.dto.response.RevenueStatsDTO;
import com.example.parking.entity.ParkingSpace;
import com.example.parking.entity.RecordStatus;
import com.example.parking.entity.SpaceStatus;
import com.example.parking.entity.SpaceType;
import com.example.parking.repository.ParkingRecordRepository;
import com.example.parking.repository.ParkingSpaceRepository;
import com.example.parking.service.StatisticsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class StatisticsServiceImpl implements StatisticsService {

    private final ParkingSpaceRepository parkingSpaceRepository;
    private final ParkingRecordRepository parkingRecordRepository;

    public StatisticsServiceImpl(ParkingSpaceRepository parkingSpaceRepository,
                                 ParkingRecordRepository parkingRecordRepository) {
        this.parkingSpaceRepository = parkingSpaceRepository;
        this.parkingRecordRepository = parkingRecordRepository;
    }

    @Override
    public OccupancyStatsDTO getOccupancyStats() {
        OccupancyStatsDTO stats = new OccupancyStatsDTO();
        List<ParkingSpace> allSpaces = parkingSpaceRepository.findAll();

        long total = allSpaces.size();
        long free = allSpaces.stream().filter(s -> s.getStatus() == SpaceStatus.LIBRE).count();
        long occupied = allSpaces.stream().filter(s -> s.getStatus() == SpaceStatus.OCCUPEE).count();
        long reserved = allSpaces.stream().filter(s -> s.getStatus() == SpaceStatus.RESERVEE).count();
        long outOfService = allSpaces.stream().filter(s -> s.getStatus() == SpaceStatus.HORS_SERVICE).count();

        double occupancyRate = total > 0 ? (double) occupied / total * 100.0 : 0.0;
        occupancyRate = Math.round(occupancyRate * 10.0) / 10.0;

        Map<String, Long> occupiedByZone = new HashMap<>();
        Map<String, Long> totalByZone = new HashMap<>();
        Map<String, Double> occupancyRateByZone = new HashMap<>();
        Map<String, Long> countByType = new HashMap<>();

        for (SpaceType type : SpaceType.values()) {
            countByType.put(type.name(), allSpaces.stream().filter(s -> s.getType() == type).count());
        }

        for (ParkingSpace space : allSpaces) {
            String zone = space.getZone();
            totalByZone.put(zone, totalByZone.getOrDefault(zone, 0L) + 1);
            if (space.getStatus() == SpaceStatus.OCCUPEE) {
                occupiedByZone.put(zone, occupiedByZone.getOrDefault(zone, 0L) + 1);
            }
        }

        for (Map.Entry<String, Long> entry : totalByZone.entrySet()) {
            String zone = entry.getKey();
            long zoneTotal = entry.getValue();
            long zoneOccupied = occupiedByZone.getOrDefault(zone, 0L);
            double rate = zoneTotal > 0 ? (double) zoneOccupied / zoneTotal * 100.0 : 0.0;
            occupancyRateByZone.put(zone, Math.round(rate * 10.0) / 10.0);
        }

        stats.setTotalSpaces(total);
        stats.setFreeSpaces(free);
        stats.setOccupiedSpaces(occupied);
        stats.setReservedSpaces(reserved);
        stats.setOutOfServiceSpaces(outOfService);
        stats.setOccupancyRatePercentage(occupancyRate);
        stats.setOccupiedByZone(occupiedByZone);
        stats.setTotalByZone(totalByZone);
        stats.setOccupancyRateByZone(occupancyRateByZone);
        stats.setCountByType(countByType);

        return stats;
    }

    @Override
    public RevenueStatsDTO getRevenueStats() {
        RevenueStatsDTO stats = new RevenueStatsDTO();

        BigDecimal totalRevenue = parkingRecordRepository.sumTotalRevenue();
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        BigDecimal todayRevenue = parkingRecordRepository.sumTodayRevenue(startOfToday);

        long completedSessions = parkingRecordRepository.countByStatus(RecordStatus.TERMINE);
        long activeSessions = parkingRecordRepository.countByStatus(RecordStatus.EN_COURS);

        Map<String, BigDecimal> revenueByZone = new HashMap<>();
        List<Object[]> zoneRevenues = parkingRecordRepository.sumRevenueByZone();
        for (Object[] row : zoneRevenues) {
            if (row != null && row.length >= 2 && row[0] != null) {
                String zone = (String) row[0];
                BigDecimal rev = (BigDecimal) row[1];
                revenueByZone.put(zone, rev != null ? rev : BigDecimal.ZERO);
            }
        }

        stats.setTotalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        stats.setTodayRevenue(todayRevenue != null ? todayRevenue : BigDecimal.ZERO);
        stats.setTotalCompletedSessions(completedSessions);
        stats.setTotalActiveSessions(activeSessions);
        stats.setRevenueByZone(revenueByZone);

        return stats;
    }
}
