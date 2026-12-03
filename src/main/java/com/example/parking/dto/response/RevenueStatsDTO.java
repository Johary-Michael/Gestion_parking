package com.example.parking.dto.response;

import java.math.BigDecimal;
import java.util.Map;

public class RevenueStatsDTO {

    private BigDecimal totalRevenue;
    private BigDecimal todayRevenue;
    private long totalCompletedSessions;
    private long totalActiveSessions;
    private Map<String, BigDecimal> revenueByZone;

    public RevenueStatsDTO() {
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public BigDecimal getTodayRevenue() {
        return todayRevenue;
    }

    public void setTodayRevenue(BigDecimal todayRevenue) {
        this.todayRevenue = todayRevenue;
    }

    public long getTotalCompletedSessions() {
        return totalCompletedSessions;
    }

    public void setTotalCompletedSessions(long totalCompletedSessions) {
        this.totalCompletedSessions = totalCompletedSessions;
    }

    public long getTotalActiveSessions() {
        return totalActiveSessions;
    }

    public void setTotalActiveSessions(long totalActiveSessions) {
        this.totalActiveSessions = totalActiveSessions;
    }

    public Map<String, BigDecimal> getRevenueByZone() {
        return revenueByZone;
    }

    public void setRevenueByZone(Map<String, BigDecimal> revenueByZone) {
        this.revenueByZone = revenueByZone;
    }
}
