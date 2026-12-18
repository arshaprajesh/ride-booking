
package com.example.driveravailability.repository;

import com.example.driveravailability.entity.Driver;
import com.example.driveravailability.entity.DriverAvailability;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class DriverAvailabilityRepositoryIntegrationTest {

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
    private DriverAvailabilityRepository availabilityRepository;

    @Test
    void shouldInsertAndUpdateDriverAvailability() {

        // 1. Create and save a driver
        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId,
                "Integration Test Driver",
                "9195550123"
        );

        driverRepository.saveAndFlush(driver);

        // 2. Create a new availability record
        DriverAvailability availability =
                new DriverAvailability(driver);

        availability.goOnline();

        // 3. Insert the new availability record
        DriverAvailability saved =
                availabilityRepository.saveAndFlush(availability);

        assertFalse(saved.isNew());
        assertTrue(saved.isOnline());
        assertTrue(saved.isAvailable());

        // 4. Read the record back from PostgreSQL
        DriverAvailability retrieved =
                availabilityRepository.findById(driverId)
                        .orElseThrow();

        assertTrue(retrieved.isOnline());
        assertTrue(retrieved.isAvailable());

        // 5. Update the existing record
        retrieved.goOffline();

        availabilityRepository.saveAndFlush(retrieved);

        // 6. Verify the updated values in PostgreSQL
        DriverAvailability updated =
                availabilityRepository.findById(driverId)
                        .orElseThrow();

        assertFalse(updated.isOnline());
        assertFalse(updated.isAvailable());
    }
}

