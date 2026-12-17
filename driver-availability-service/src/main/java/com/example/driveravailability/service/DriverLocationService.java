package com.example.driveravailability.service;

import com.example.driveravailability.entity.Driver;
import com.example.driveravailability.entity.DriverLocation;
import com.example.driveravailability.repository.DriverLocationRepository;
import com.example.driveravailability.exception.ResourceNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class DriverLocationService {

    private static final Logger log =
            LoggerFactory.getLogger(DriverLocationService.class);

    private final DriverService driverService;
    private final DriverLocationRepository locationRepository;

    public DriverLocationService(
            DriverService driverService,
            DriverLocationRepository locationRepository) {
        this.driverService = driverService;
        this.locationRepository = locationRepository;
    }

    @Transactional
    public DriverLocation updateLocation(
            UUID driverId,
            BigDecimal latitude,
            BigDecimal longitude) {

        log.info("Updating location for driver: {}", driverId);

        Driver driver = driverService.getDriver(driverId);

        DriverLocation location = locationRepository.findById(driverId)
                .orElseGet(() -> new DriverLocation(
                        driver, latitude, longitude
                ));

        try {
            location.updateLocation(latitude, longitude);
        } catch (IllegalArgumentException exception) {
            log.warn(
                    "Invalid location update rejected for driver: {}",
                    driverId
            );
            throw exception;
        }

        DriverLocation saved = locationRepository.save(location);

        log.info("Driver location updated successfully. Driver ID: {}", driverId);

        return saved;
    }

    @Transactional(readOnly = true)
    public DriverLocation getLocation(UUID driverId) {

        log.debug("Looking up location for driver: {}", driverId);

        return locationRepository.findById(driverId)
                .orElseThrow(() -> {
                    log.warn("Location not found for driver: {}", driverId);

                    return new ResourceNotFoundException(
                            "Location not found for driver: " + driverId
                    );
                });
    }
}
