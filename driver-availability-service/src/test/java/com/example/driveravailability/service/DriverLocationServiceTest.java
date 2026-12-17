
package com.example.driveravailability.service;

import com.example.driveravailability.entity.Driver;
import com.example.driveravailability.entity.DriverLocation;
import com.example.driveravailability.repository.DriverLocationRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.example.driveravailability.exception.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class DriverLocationServiceTest {

    @Mock
    private DriverService driverService;

    @Mock
    private DriverLocationRepository locationRepository;

    @InjectMocks
    private DriverLocationService locationService;

    @Test
    void shouldCreateDriverLocationSuccessfully() { // Test case to verify successful creation of a driver location

        // Arrange
        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId,
                "Rahul",
                "9195550101"
        );

        BigDecimal latitude = new BigDecimal("35.7796");
        BigDecimal longitude = new BigDecimal("-78.6382");

        when(driverService.getDriver(driverId))
                .thenReturn(driver);

        when(locationRepository.findById(driverId))
                .thenReturn(Optional.empty());

        when(locationRepository.save(any(DriverLocation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        DriverLocation result = locationService.updateLocation(
                driverId,
                latitude,
                longitude
        );

        // Assert
        assertNotNull(result);
        assertEquals(0, latitude.compareTo(result.getLatitude()));
        assertEquals(0, longitude.compareTo(result.getLongitude()));

        verify(driverService).getDriver(driverId);
        verify(locationRepository).findById(driverId);
        verify(locationRepository).save(any(DriverLocation.class));
    }
    @Test
    void shouldUpdateExistingDriverLocationSuccessfully() { //  update of an existing driver location

        // Arrange
        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId,
                "Rahul",
                "9195550101"
        );

        DriverLocation existingLocation = new DriverLocation(
                driver,
                new BigDecimal("35.7796"),
                new BigDecimal("-78.6382")
        );

        BigDecimal newLatitude = new BigDecimal("35.7800");
        BigDecimal newLongitude = new BigDecimal("-78.6390");

        when(driverService.getDriver(driverId))
                .thenReturn(driver);

        when(locationRepository.findById(driverId))
                .thenReturn(Optional.of(existingLocation));

        when(locationRepository.save(any(DriverLocation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        DriverLocation result = locationService.updateLocation(
                driverId,
                newLatitude,
                newLongitude
        );

        // Assert
        assertNotNull(result);

        assertEquals(0, newLatitude.compareTo(result.getLatitude()));
        assertEquals(0, newLongitude.compareTo(result.getLongitude()));

        verify(driverService).getDriver(driverId);
        verify(locationRepository).findById(driverId);
        verify(locationRepository).save(existingLocation);
    }

    @Test
    void shouldThrowExceptionWhenLatitudeIsInvalid() { // Invalid latitude rejection

        // Arrange
        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId,
                "Rahul",
                "9195550101"
        );

        BigDecimal invalidLatitude = new BigDecimal("120");
        BigDecimal longitude = new BigDecimal("-78.6382");

        when(driverService.getDriver(driverId))
                .thenReturn(driver);

        when(locationRepository.findById(driverId))
                .thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> locationService.updateLocation(
                        driverId,
                        invalidLatitude,
                        longitude
                )
        );

        // Verify
        verify(driverService).getDriver(driverId);
        verify(locationRepository).findById(driverId);

        verify(locationRepository, never())
                .save(any(DriverLocation.class));
    }

    @Test
    void shouldThrowExceptionWhenLongitudeIsInvalid() { // Invalid longitude rejection

        // Arrange
        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId,
                "Rahul",
                "9195550101"
        );

        BigDecimal latitude = new BigDecimal("35.7796");
        BigDecimal invalidLongitude = new BigDecimal("-200");

        when(driverService.getDriver(driverId))
                .thenReturn(driver);

        when(locationRepository.findById(driverId))
                .thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> locationService.updateLocation(
                        driverId,
                        latitude,
                        invalidLongitude
                )
        );

        // Verify
        verify(driverService).getDriver(driverId);
        verify(locationRepository).findById(driverId);

        verify(locationRepository, never())
                .save(any(DriverLocation.class));
    }
    @Test
    void shouldThrowExceptionWhenDriverLocationDoesNotExist() { // Location record not found for driver

        // Arrange
        UUID driverId = UUID.randomUUID();

        when(locationRepository.findById(driverId))
                .thenReturn(Optional.empty());

        // Act and Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> locationService.getLocation(driverId)
        );

        // Assert exception message
        assertEquals(
                "Location not found for driver: " + driverId,
                exception.getMessage()
        );

        // Verify repository interaction
        verify(locationRepository).findById(driverId);
    }
}
