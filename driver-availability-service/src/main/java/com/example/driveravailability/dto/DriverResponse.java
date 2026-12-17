package com.example.driveravailability.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record DriverResponse(
        UUID id,
        String name,
        String phone,
        String status,
        LocalDateTime createdAt
) {
}
