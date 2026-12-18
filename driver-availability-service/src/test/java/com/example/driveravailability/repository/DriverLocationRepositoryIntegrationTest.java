
package com.example.driveravailability.repository;

import com.example.driveravailability.entity.Driver;
import com.example.driveravailability.entity.DriverLocation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class DriverLocationRepositoryIntegrationTest {

    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer(
                DockerImageName.parse("ride-booking-postgres:18.7-postgis")
                        .asCompatibleSubstituteFor("postgres")
        )
         .withInitScript("create-postgis-extension.sql");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);

        registry.add("spring.flyway.enabled", () -> true);
        registry.add("spring.flyway.schemas",
                () -> "driver_availability");
        registry.add("spring.flyway.default-schema",
                () -> "driver_availability");
        registry.add("spring.flyway.create-schemas", () -> true);

        registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
        registry.add(
                "spring.jpa.properties.hibernate.default_schema",
                () -> "driver_availability"
        );
    }

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private DriverLocationRepository locationRepository;

    @Test
    void shouldInsertReadAndUpdateDriverLocation() {

        // 1. Create and save a driver
        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId,
                "Location Integration Driver",
                "9195550124"
        );

        driverRepository.saveAndFlush(driver);

        // 2. Create a new driver location
        DriverLocation location = new DriverLocation(
                driver,
                new BigDecimal("35.7796000"),
                new BigDecimal("-78.6382000")
        );

        // 3. Insert location into PostgreSQL
        DriverLocation saved =
                locationRepository.saveAndFlush(location);

        assertEquals(driverId, saved.getDriverId());

        // 4. Retrieve location from PostgreSQL
        DriverLocation retrieved =
                locationRepository.findById(driverId)
                        .orElseThrow();

        assertEquals(
                new BigDecimal("35.7796000"),
                retrieved.getLatitude()
        );

        assertEquals(
                new BigDecimal("-78.6382000"),
                retrieved.getLongitude()
        );

        // 5. Update the driver's location
        retrieved.updateLocation(
                new BigDecimal("35.9000000"),
                new BigDecimal("-78.7000000")
        );

        locationRepository.saveAndFlush(retrieved);

        // 6. Verify updated location
        DriverLocation updated =
                locationRepository.findById(driverId)
                        .orElseThrow();

        assertEquals(
                new BigDecimal("35.9000000"),
                updated.getLatitude()
        );

        assertEquals(
                new BigDecimal("-78.7000000"),
                updated.getLongitude()
        );
    }
}

