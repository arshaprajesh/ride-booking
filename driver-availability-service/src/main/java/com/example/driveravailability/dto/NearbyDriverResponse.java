package com.example.driveravailability.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record NearbyDriverResponse(
        UUID driverId,
        String name,
        BigDecimal latitude,
        BigDecimal longitude,
        double distanceMeters
) {
}
