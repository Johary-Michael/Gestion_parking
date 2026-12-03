package com.example.parking.util;

import com.example.parking.entity.ParkingSpace;
import com.example.parking.entity.SpaceType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class PricingCalculator {

    // Overdue penalty multiplier (50% majoration)
    public static final BigDecimal OVERSTAY_PENALTY_MULTIPLIER = new BigDecimal("1.50");
    public static final int GRACE_PERIOD_MINUTES = 15;

    public static class PricingResult {
        private final BigDecimal baseFee;
        private final BigDecimal overstayFee;
        private final BigDecimal totalFee;
        private final long actualDurationMinutes;
        private final long overstayMinutes;
        private final boolean subscriptionApplied;

        public PricingResult(BigDecimal baseFee, BigDecimal overstayFee, BigDecimal totalFee,
                             long actualDurationMinutes, long overstayMinutes, boolean subscriptionApplied) {
            this.baseFee = baseFee;
            this.overstayFee = overstayFee;
            this.totalFee = totalFee;
            this.actualDurationMinutes = actualDurationMinutes;
            this.overstayMinutes = overstayMinutes;
            this.subscriptionApplied = subscriptionApplied;
        }

        public BigDecimal getBaseFee() {
            return baseFee;
        }

        public BigDecimal getOverstayFee() {
            return overstayFee;
        }

        public BigDecimal getTotalFee() {
            return totalFee;
        }

        public long getActualDurationMinutes() {
            return actualDurationMinutes;
        }

        public long getOverstayMinutes() {
            return overstayMinutes;
        }

        public boolean isSubscriptionApplied() {
            return subscriptionApplied;
        }
    }

    /**
     * Determines base hourly rate according to zone
     */
    public BigDecimal getBaseRateForZone(String zone) {
        if (zone == null) return new BigDecimal("10000.00");
        return switch (zone.toUpperCase().trim()) {
            case "ZONE A" -> new BigDecimal("17500.00");
            case "ZONE B" -> new BigDecimal("10000.00");
            case "ZONE C" -> new BigDecimal("7500.00");
            default -> new BigDecimal("10000.00");
        };
    }

    /**
     * Multiplier depending on space type
     */
    public BigDecimal getTypeMultiplier(SpaceType type) {
        if (type == null) return BigDecimal.ONE;
        return switch (type) {
            case VIP -> new BigDecimal("1.50");
            case PMR -> new BigDecimal("0.80");
            case ABONNE, STANDARD -> BigDecimal.ONE;
        };
    }

    /**
     * Compute full fee breakdown taking into account:
     * - actual vs expected duration
     * - active subscription
     * - space hourly rate and zone
     * - overstay majoration (1.5x)
     */
    public PricingResult calculate(ParkingSpace space,
                                   LocalDateTime entryTime,
                                   LocalDateTime exitTime,
                                   Long expectedDurationMinutes,
                                   boolean hasActiveSubscription) {

        if (exitTime == null) {
            exitTime = LocalDateTime.now();
        }

        long actualDuration = Math.max(0, Duration.between(entryTime, exitTime).toMinutes());

        // Grace period: free if stayed under 15 minutes
        if (actualDuration <= GRACE_PERIOD_MINUTES) {
            return new PricingResult(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                    actualDuration, 0L, hasActiveSubscription);
        }

        BigDecimal hourlyRate = (space.getHourlyRate() != null && space.getHourlyRate().compareTo(BigDecimal.ZERO) > 0)
                ? space.getHourlyRate()
                : getBaseRateForZone(space.getZone());

        BigDecimal multiplier = getTypeMultiplier(space.getType());
        BigDecimal effectiveHourlyRate = hourlyRate.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);

        long overstayMinutes = 0L;
        if (expectedDurationMinutes != null && expectedDurationMinutes > 0 && actualDuration > expectedDurationMinutes) {
            overstayMinutes = actualDuration - expectedDurationMinutes;
        }

        // Active subscription: base stay is covered (0 Ar)
        if (hasActiveSubscription) {
            if (overstayMinutes > 0) {
                // If overstay, penalize overstay with majoration
                BigDecimal overstayHours = BigDecimal.valueOf(Math.ceil(overstayMinutes / 60.0));
                BigDecimal overstayFee = overstayHours
                        .multiply(effectiveHourlyRate)
                        .multiply(OVERSTAY_PENALTY_MULTIPLIER)
                        .setScale(2, RoundingMode.HALF_UP);

                return new PricingResult(BigDecimal.ZERO, overstayFee, overstayFee,
                        actualDuration, overstayMinutes, true);
            }
            return new PricingResult(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                    actualDuration, 0L, true);
        }

        // Standard user without active subscription
        if (overstayMinutes > 0) {
            long standardMinutes = expectedDurationMinutes != null ? expectedDurationMinutes : actualDuration - overstayMinutes;
            BigDecimal standardHours = BigDecimal.valueOf(Math.ceil(standardMinutes / 60.0));
            BigDecimal baseFee = standardHours.multiply(effectiveHourlyRate).setScale(2, RoundingMode.HALF_UP);

            BigDecimal overstayHours = BigDecimal.valueOf(Math.ceil(overstayMinutes / 60.0));
            BigDecimal overstayFee = overstayHours
                    .multiply(effectiveHourlyRate)
                    .multiply(OVERSTAY_PENALTY_MULTIPLIER)
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal totalFee = baseFee.add(overstayFee).setScale(2, RoundingMode.HALF_UP);

            return new PricingResult(baseFee, overstayFee, totalFee, actualDuration, overstayMinutes, false);
        } else {
            BigDecimal regularHours = BigDecimal.valueOf(Math.ceil(actualDuration / 60.0));
            BigDecimal baseFee = regularHours.multiply(effectiveHourlyRate).setScale(2, RoundingMode.HALF_UP);

            return new PricingResult(baseFee, BigDecimal.ZERO, baseFee, actualDuration, 0L, false);
        }
    }
}
