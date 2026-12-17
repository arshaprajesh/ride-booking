
package com.example.driveravailability.service;

import com.example.driveravailability.entity.Driver;
import com.example.driveravailability.entity.DriverAvailability;
import com.example.driveravailability.repository.DriverAvailabilityRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.example.driveravailability.exception.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class DriverAvailabilityServiceTest {

    @Mock
    private DriverService driverService;

    @Mock
    private DriverAvailabilityRepository availabilityRepository;

    @InjectMocks
    private DriverAvailabilityService availabilityService;

    @Test
    void shouldPutDriverOnlineSuccessfully() { // Driver successfully goes online

        // Arrange
        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId,
                "Rahul",
                "9195550101"
        );

        when(driverService.getDriver(driverId))
                .thenReturn(driver);

        when(availabilityRepository.findById(driverId))
                .thenReturn(Optional.empty());

        when(availabilityRepository.save(any(DriverAvailability.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        DriverAvailability result = availabilityService.goOnline(driverId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isOnline());
        assertTrue(result.isAvailable());

        verify(driverService).getDriver(driverId);
        verify(availabilityRepository).findById(driverId);
        verify(availabilityRepository).save(any(DriverAvailability.class));
    }

    @Test
    void shouldPutDriverOfflineSuccessfully() { // Driver successfully goes offline

        // Arrange
        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId,
                "Rahul",
                "9195550101"
        );

        DriverAvailability availability = new DriverAvailability(driver);
        availability.goOnline();

        when(availabilityRepository.findById(driverId))
                .thenReturn(Optional.of(availability));

        when(availabilityRepository.save(any(DriverAvailability.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        DriverAvailability result = availabilityService.goOffline(driverId);

        // Assert
        assertNotNull(result);
        assertFalse(result.isOnline());
        assertFalse(result.isAvailable());

        verify(availabilityRepository).findById(driverId);
        verify(availabilityRepository).save(any(DriverAvailability.class));
    }

    @Test
    void shouldMarkDriverUnavailableSuccessfully() { // Driver is online but successfully marked as unavailable (in riding or busy)

        // Arrange
        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId,
                "Rahul",
                "9195550101"
        );

        DriverAvailability availability = new DriverAvailability(driver);
        availability.goOnline();

        when(availabilityRepository.findById(driverId))
                .thenReturn(Optional.of(availability));

        when(availabilityRepository.save(any(DriverAvailability.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        DriverAvailability result =
                availabilityService.markUnavailable(driverId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isOnline());
        assertFalse(result.isAvailable());

        verify(availabilityRepository).findById(driverId);
        verify(availabilityRepository).save(any(DriverAvailability.class));
    }

    @Test
    void shouldMarkDriverAvailableSuccessfully() { // Driver successfully marked as available(online and available for rides)

        // Arrange
        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId,
                "Rahul",
                "9195550101"
        );

        DriverAvailability availability = new DriverAvailability(driver);
        availability.goOnline();
        availability.markUnavailable();

        when(availabilityRepository.findById(driverId))
                .thenReturn(Optional.of(availability));

        when(availabilityRepository.save(any(DriverAvailability.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        DriverAvailability result =
                availabilityService.markAvailable(driverId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isOnline());
        assertTrue(result.isAvailable());

        verify(availabilityRepository).findById(driverId);
        verify(availabilityRepository).save(any(DriverAvailability.class));
    }

    @Test
    void shouldThrowExceptionWhenOfflineDriverIsMarkedAvailable() { // Driver is offline and cannot be marked as available(unavailable)

        // Arrange
        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId,
                "Rahul",
                "9195550101"
        );

        DriverAvailability availability = new DriverAvailability(driver);

        when(availabilityRepository.findById(driverId))
                .thenReturn(Optional.of(availability));

        // Act and Assert
        assertThrows(
                IllegalStateException.class,
                () -> availabilityService.markAvailable(driverId)
        );

        // Verify
        verify(availabilityRepository).findById(driverId);

        verify(availabilityRepository, never())
                .save(any(DriverAvailability.class));
    }

    @Test
    void shouldThrowExceptionWhenAvailabilityRecordDoesNotExist() { // Availability record not found for driver

        // Arrange
        UUID driverId = UUID.randomUUID();

        when(availabilityRepository.findById(driverId))
                .thenReturn(Optional.empty());

        // Act and Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> availabilityService.getAvailability(driverId)
        );

        // Assert exception message
        assertEquals(
                "Availability record not found for driver: " + driverId,
                exception.getMessage()
        );

        // Verify repository interaction
        verify(availabilityRepository).findById(driverId);
    }
}
