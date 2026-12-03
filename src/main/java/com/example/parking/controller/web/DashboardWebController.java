package com.example.parking.controller.web;

import com.example.parking.dto.response.OccupancyStatsDTO;
import com.example.parking.dto.response.RevenueStatsDTO;
import com.example.parking.repository.ParkingRecordRepository;
import com.example.parking.service.ParkingRecordService;
import com.example.parking.service.ParkingSpaceService;
import com.example.parking.service.StatisticsService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class DashboardWebController {

    private final StatisticsService statisticsService;
    private final ParkingRecordService parkingRecordService;
    private final ParkingSpaceService parkingSpaceService;
    private final ParkingRecordRepository parkingRecordRepository;

    public DashboardWebController(StatisticsService statisticsService,
                                  ParkingRecordService parkingRecordService,
                                  ParkingSpaceService parkingSpaceService,
                                  ParkingRecordRepository parkingRecordRepository) {
        this.statisticsService = statisticsService;
        this.parkingRecordService = parkingRecordService;
        this.parkingSpaceService = parkingSpaceService;
        this.parkingRecordRepository = parkingRecordRepository;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        OccupancyStatsDTO occupancy = statisticsService.getOccupancyStats();
        RevenueStatsDTO revenue = statisticsService.getRevenueStats();

        model.addAttribute("occupancy", occupancy);
        model.addAttribute("revenue", revenue);
        model.addAttribute("activeRecords", parkingRecordService.getActiveRecords());
        model.addAttribute("recentRecords", parkingRecordService.getAllRecords(
                PageRequest.of(0, 5, Sort.by("entryTime").descending())
        ).getContent());
        model.addAttribute("spaces", parkingSpaceService.getAllSpacesList());
        model.addAttribute("activeNav", "dashboard");

        return "dashboard";
    }
}
