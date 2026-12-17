
package com.example.driveravailability.service;

import com.example.driveravailability.entity.Driver;
import com.example.driveravailability.repository.DriverRepository;
import com.example.driveravailability.exception.ResourceNotFoundException;
import com.example.driveravailability.exception.DuplicateResourceException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DriverService {

    private static final Logger log =
            LoggerFactory.getLogger(DriverService.class);

    private final DriverRepository driverRepository;

    public DriverService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @Transactional
    public Driver registerDriver(String name, String phone) {

        log.info("Registering a new driver");

        if (driverRepository.findByPhone(phone).isPresent()) {

            log.warn("Driver registration rejected: duplicate phone number");

            throw new DuplicateResourceException(
                    "A driver with this phone number already exists"
            );
        }

        Driver driver = new Driver(
                UUID.randomUUID(),
                name,
                phone
        );

        Driver savedDriver = driverRepository.save(driver);

        log.info("Driver registered successfully. Driver ID: {}",
                savedDriver.getId());

        return savedDriver;
    }

    @Transactional(readOnly = true)
    public Driver getDriver(UUID driverId) {

        log.debug("Looking up driver with ID: {}", driverId);

        return driverRepository.findById(driverId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Driver not found: " + driverId
                        ));
    }
}
