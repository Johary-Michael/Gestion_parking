package com.example.parking.dto.response;

import java.util.Map;

public class OccupancyStatsDTO {

    private long totalSpaces;
    private long freeSpaces;
    private long occupiedSpaces;
    private long reservedSpaces;
    private long outOfServiceSpaces;
    private double occupancyRatePercentage;
    private Map<String, Long> occupiedByZone;
    private Map<String, Long> totalByZone;
    private Map<String, Double> occupancyRateByZone;
    private Map<String, Long> countByType;

    public OccupancyStatsDTO() {
    }

    public long getTotalSpaces() {
        return totalSpaces;
    }

    public void setTotalSpaces(long totalSpaces) {
        this.totalSpaces = totalSpaces;
    }

    public long getFreeSpaces() {
        return freeSpaces;
    }

    public void setFreeSpaces(long freeSpaces) {
        this.freeSpaces = freeSpaces;
    }

    public long getOccupiedSpaces() {
        return occupiedSpaces;
    }

    public void setOccupiedSpaces(long occupiedSpaces) {
        this.occupiedSpaces = occupiedSpaces;
    }

    public long getReservedSpaces() {
        return reservedSpaces;
    }

    public void setReservedSpaces(long reservedSpaces) {
        this.reservedSpaces = reservedSpaces;
    }

    public long getOutOfServiceSpaces() {
        return outOfServiceSpaces;
    }

    public void setOutOfServiceSpaces(long outOfServiceSpaces) {
        this.outOfServiceSpaces = outOfServiceSpaces;
    }

    public double getOccupancyRatePercentage() {
        return occupancyRatePercentage;
    }

    public void setOccupancyRatePercentage(double occupancyRatePercentage) {
        this.occupancyRatePercentage = occupancyRatePercentage;
    }

    public Map<String, Long> getOccupiedByZone() {
        return occupiedByZone;
    }

    public void setOccupiedByZone(Map<String, Long> occupiedByZone) {
        this.occupiedByZone = occupiedByZone;
    }

    public Map<String, Long> getTotalByZone() {
        return totalByZone;
    }

    public void setTotalByZone(Map<String, Long> totalByZone) {
        this.totalByZone = totalByZone;
    }

    public Map<String, Double> getOccupancyRateByZone() {
        return occupancyRateByZone;
    }

    public void setOccupancyRateByZone(Map<String, Double> occupancyRateByZone) {
        this.occupancyRateByZone = occupancyRateByZone;
    }

    public Map<String, Long> getCountByType() {
        return countByType;
    }

    public void setCountByType(Map<String, Long> countByType) {
        this.countByType = countByType;
    }
}
