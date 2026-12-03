package com.example.parking.service;

import com.example.parking.dto.response.OccupancyStatsDTO;
import com.example.parking.dto.response.RevenueStatsDTO;

public interface StatisticsService {

    OccupancyStatsDTO getOccupancyStats();

    RevenueStatsDTO getRevenueStats();
}
