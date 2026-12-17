
package com.example.driveravailability.repository;

import com.example.driveravailability.entity.DriverAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DriverAvailabilityRepository
        extends JpaRepository<DriverAvailability, UUID> {

}
