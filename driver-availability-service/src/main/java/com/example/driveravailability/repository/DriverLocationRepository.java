
package com.example.driveravailability.repository;

import com.example.driveravailability.entity.DriverLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DriverLocationRepository
        extends JpaRepository<DriverLocation, UUID> {

}
