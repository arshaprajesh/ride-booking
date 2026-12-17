package com.example.driveravailability.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record DriverAvailabilityResponse(
        UUID driverId,
        boolean online,
        boolean available,
        LocalDateTime updatedAt
) {
}
