package com.example.driveravailability.repository;

import com.example.driveravailability.dto.NearbyDriverResponse;
import com.example.driveravailability.entity.Driver;
import com.example.driveravailability.entity.DriverAvailability;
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
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@Transactional
class NearbyDriverRepositoryIntegrationTest {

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
        registry.add("spring.flyway.schemas", () -> "driver_availability");
        registry.add("spring.flyway.default-schema", () -> "driver_availability");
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

    @Autowired
    private DriverLocationRepository locationRepository;

    @Autowired
    private NearbyDriverRepository nearbyDriverRepository;

    @Test
    void shouldReturnOnlyNearbyAvailableDriversOrderedByDistance() {

        // Search point: Raleigh, NC.
        BigDecimal searchLatitude = new BigDecimal("35.7796");
        BigDecimal searchLongitude = new BigDecimal("-78.6382");

        // Driver 1: eligible and close.
        Driver nearestDriver = createDriver(
                "Nearest Driver",
                "9195550301",
                new BigDecimal("35.7800"),
                new BigDecimal("-78.6382"),
                true,
                true
        );

        // Driver 2: eligible but farther away.
        Driver fartherDriver = createDriver(
                "Farther Driver",
                "9195550302",
                new BigDecimal("35.7890"),
                new BigDecimal("-78.6382"),
                true,
                true
        );

        // Driver 3: online, but unavailable.
        createDriver(
                "Unavailable Driver",
                "9195550303",
                new BigDecimal("35.7797"),
                new BigDecimal("-78.6382"),
                true,
                false
        );

        // Driver 4: offline.
        createDriver(
                "Offline Driver",
                "9195550304",
                new BigDecimal("35.7798"),
                new BigDecimal("-78.6382"),
                false,
                false
        );

        // Driver 5: inactive, even though online and available.
        Driver inactiveDriver = createDriver(
                "Inactive Driver",
                "9195550305",
                new BigDecimal("35.7799"),
                new BigDecimal("-78.6382"),
                true,
                true
        );

        inactiveDriver.setStatus("INACTIVE");
        driverRepository.saveAndFlush(inactiveDriver);

        // Search within 2 km, with a maximum of 10 results.
        List<NearbyDriverResponse> results =
                nearbyDriverRepository.findNearbyAvailableDrivers(
                        searchLatitude,
                        searchLongitude,
                        2000,
                        10
                );

        // Only the two eligible active drivers should be returned.
        assertEquals(2, results.size());

        // The nearest driver must appear first.
        assertEquals(nearestDriver.getId(), results.get(0).driverId());
        assertEquals(fartherDriver.getId(), results.get(1).driverId());

        // Distances must be in ascending order.
        assertTrue(
                results.get(0).distanceMeters()
                        < results.get(1).distanceMeters()
        );

        // Both results must be within the requested radius.
        assertTrue(results.get(0).distanceMeters() <= 2000);
        assertTrue(results.get(1).distanceMeters() <= 2000);
    }

    @Test
    void shouldRespectRequestedRadiusAndLimit() {

        // Create two eligible drivers at different distances.
        Driver nearDriver = createDriver(
                "Radius Near Driver",
                "9195550311",
                new BigDecimal("35.7800"),
                new BigDecimal("-78.6382"),
                true,
                true
        );

        createDriver(
                "Radius Far Driver",
                "9195550312",
                new BigDecimal("35.7890"),
                new BigDecimal("-78.6382"),
                true,
                true
        );

        List<NearbyDriverResponse> results =
                nearbyDriverRepository.findNearbyAvailableDrivers(
                        new BigDecimal("35.7796"),
                        new BigDecimal("-78.6382"),
                        1000,
                        1
                );

        // Only the nearest driver should be returned.
        assertEquals(1, results.size());
        assertEquals(nearDriver.getId(), results.get(0).driverId());
        assertTrue(results.get(0).distanceMeters() <= 1000);
    }

    private Driver createDriver(
            String name,
            String phone,
            BigDecimal latitude,
            BigDecimal longitude,
            boolean online,
            boolean available) {

        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(driverId, name, phone);
        driverRepository.saveAndFlush(driver);

        DriverAvailability availability =
                new DriverAvailability(driver);

        if (online) {
            availability.goOnline();

            if (!available) {
                availability.markUnavailable();
            }
        }

        availabilityRepository.saveAndFlush(availability);

        DriverLocation location =
                new DriverLocation(driver, latitude, longitude);

        locationRepository.saveAndFlush(location);

        return driver;
    }
}
