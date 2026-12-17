
package com.example.driveravailability.controller;

import com.example.driveravailability.dto.DriverLocationResponse;
import com.example.driveravailability.entity.DriverLocation;
import com.example.driveravailability.service.DriverLocationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/drivers/{driverId}/location")
public class DriverLocationController {

    private final DriverLocationService locationService;

    public DriverLocationController(DriverLocationService locationService) {
        this.locationService = locationService;
    }

    @PutMapping
    public DriverLocationResponse updateLocation(
            @PathVariable UUID driverId,
            @Valid @RequestBody UpdateLocationRequest request) {

        DriverLocation location = locationService.updateLocation(
                driverId,
                request.latitude(),
                request.longitude()
        );

        return toResponse(location);
    }

    @GetMapping
    public DriverLocationResponse getLocation(@PathVariable UUID driverId) {

        DriverLocation location = locationService.getLocation(driverId);

        return toResponse(location);
    }

    private DriverLocationResponse toResponse(DriverLocation location) {
        return new DriverLocationResponse(
                location.getDriverId(),
                location.getLatitude(),
                location.getLongitude(),
                location.getUpdatedAt()
        );
    }

    public record UpdateLocationRequest(

            @NotNull(message = "Latitude is required")
            @DecimalMin(value = "-90.0", message = "Latitude must be at least -90")
            @DecimalMax(value = "90.0", message = "Latitude must not exceed 90")
            BigDecimal latitude,

            @NotNull(message = "Longitude is required")
            @DecimalMin(value = "-180.0", message = "Longitude must be at least -180")
            @DecimalMax(value = "180.0", message = "Longitude must not exceed 180")
            BigDecimal longitude

    ) {}
}
