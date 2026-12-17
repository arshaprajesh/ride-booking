
package com.example.driveravailability.service;

import com.example.driveravailability.entity.Driver;
import com.example.driveravailability.entity.DriverAvailability;
import com.example.driveravailability.repository.DriverAvailabilityRepository;
import com.example.driveravailability.exception.ResourceNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DriverAvailabilityService {

    private static final Logger log =
            LoggerFactory.getLogger(DriverAvailabilityService.class);

    private final DriverService driverService;
    private final DriverAvailabilityRepository availabilityRepository;

    public DriverAvailabilityService(
            DriverService driverService,
            DriverAvailabilityRepository availabilityRepository) {
        this.driverService = driverService;
        this.availabilityRepository = availabilityRepository;
    }

    @Transactional
    public DriverAvailability goOnline(UUID driverId) {

        log.info("Driver going online. Driver ID: {}", driverId);

        Driver driver = driverService.getDriver(driverId);

        DriverAvailability availability = availabilityRepository
                .findById(driverId)
                .orElseGet(() -> new DriverAvailability(driver));

        availability.goOnline();

        DriverAvailability saved = availabilityRepository.save(availability);

        log.info("Driver is now online and available. Driver ID: {}", driverId);

        return saved;
    }

    @Transactional
    public DriverAvailability goOffline(UUID driverId) {

        log.info("Driver going offline. Driver ID: {}", driverId);

        DriverAvailability availability = getAvailability(driverId);

        availability.goOffline();

        DriverAvailability saved = availabilityRepository.save(availability);

        log.info("Driver is now offline. Driver ID: {}", driverId);

        return saved;
    }

    @Transactional
    public DriverAvailability markUnavailable(UUID driverId) {

        log.info("Marking driver unavailable. Driver ID: {}", driverId);

        DriverAvailability availability = getAvailability(driverId);

        availability.markUnavailable();

        DriverAvailability saved = availabilityRepository.save(availability);

        log.info("Driver marked unavailable. Driver ID: {}", driverId);

        return saved;
    }

    @Transactional
    public DriverAvailability markAvailable(UUID driverId) {

        log.info("Marking driver available. Driver ID: {}", driverId);

        DriverAvailability availability = getAvailability(driverId);

        try {
            availability.markAvailable();
        } catch (IllegalStateException exception) {
            log.warn(
                    "Cannot mark offline driver as available. Driver ID: {}",
                    driverId
            );
            throw exception;
        }

        DriverAvailability saved = availabilityRepository.save(availability);

        log.info("Driver marked available. Driver ID: {}", driverId);

        return saved;
    }

    @Transactional(readOnly = true)
    public DriverAvailability getAvailability(UUID driverId) {

        log.debug("Looking up availability. Driver ID: {}", driverId);

        return availabilityRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Availability record not found for driver: " + driverId
                ));
    }
}
