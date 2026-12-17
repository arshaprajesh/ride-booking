package com.example.driveravailability.controller;

import com.example.driveravailability.dto.DriverAvailabilityResponse;
import com.example.driveravailability.entity.DriverAvailability;
import com.example.driveravailability.service.DriverAvailabilityService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/drivers/{driverId}/availability")
public class DriverAvailabilityController {

    private final DriverAvailabilityService availabilityService;

    public DriverAvailabilityController(
            DriverAvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @PutMapping("/online")
    public DriverAvailabilityResponse goOnline(@PathVariable UUID driverId) {
        return toResponse(availabilityService.goOnline(driverId));
    }

    @PutMapping("/offline")
    public DriverAvailabilityResponse goOffline(@PathVariable UUID driverId) {
        return toResponse(availabilityService.goOffline(driverId));
    }

    @PutMapping("/available")
    public DriverAvailabilityResponse markAvailable(@PathVariable UUID driverId) {
        return toResponse(availabilityService.markAvailable(driverId));
    }

    @PutMapping("/unavailable")
    public DriverAvailabilityResponse markUnavailable(@PathVariable UUID driverId) {
        return toResponse(availabilityService.markUnavailable(driverId));
    }

    @GetMapping
    public DriverAvailabilityResponse getAvailability(@PathVariable UUID driverId) {
        return toResponse(availabilityService.getAvailability(driverId));
    }

    private DriverAvailabilityResponse toResponse(DriverAvailability availability) {
        return new DriverAvailabilityResponse(
                availability.getDriverId(),
                availability.isOnline(),
                availability.isAvailable(),
                availability.getUpdatedAt()
        );
    }
}
