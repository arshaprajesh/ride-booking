
package com.example.driveravailability.service;

import com.example.driveravailability.entity.Driver;
import com.example.driveravailability.repository.DriverRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.example.driveravailability.exception.DuplicateResourceException;
import com.example.driveravailability.exception.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class DriverServiceTest {

    @Mock
    private DriverRepository driverRepository;

    @InjectMocks
    private DriverService driverService;

    @BeforeEach
    void setUp() {
        // Mockito initializes mocks automatically.
    }

    @Test
    void shouldRegisterDriverSuccessfully() { // new driver registration

        // Arrange
        String name = "Rahul";
        String phone = "9195550101";

        Driver savedDriver = new Driver(
                UUID.randomUUID(),
                name,
                phone
        );

        when(driverRepository.findByPhone(phone))
                .thenReturn(Optional.empty());

        when(driverRepository.save(any(Driver.class)))
                .thenReturn(savedDriver);

        // Act
        Driver result = driverService.registerDriver(name, phone);

        // Assert
        assertNotNull(result);
        assertEquals(name, result.getName());
        assertEquals(phone, result.getPhone());

        verify(driverRepository).findByPhone(phone);
        verify(driverRepository).save(any(Driver.class));
    }

    @Test
    void shouldThrowExceptionWhenPhoneNumberAlreadyExists() { // Duplicate phone rejection

        // Arrange
        String name = "Rahul";
        String phone = "9195550101";

        Driver existingDriver = new Driver(
                UUID.randomUUID(),
                name,
                phone
        );

        when(driverRepository.findByPhone(phone))
                .thenReturn(Optional.of(existingDriver));//tells Mockito that a driver with this phone number already exists.

        // Act and Assert
        DuplicateResourceException exception = assertThrows(//verifies that registerDriver() throws DuplicateResourceException.
                DuplicateResourceException.class,
                () -> driverService.registerDriver(name, phone)
        );

        assertEquals( //checks that the exception message is correct.
                "A driver with this phone number already exists",
                exception.getMessage()
        );

        verify(driverRepository).findByPhone(phone); //confirms the repository was checked.

        verify(driverRepository, never())
                .save(any(Driver.class));//confirms that no new driver was saved.
    }

    @Test
    void shouldGetDriverSuccessfully() {// Existing driver retrieval

        // Arrange
        UUID driverId = UUID.randomUUID();

        Driver existingDriver = new Driver(
                driverId,
                "Rahul",
                "9195550101"
        );

        when(driverRepository.findById(driverId))
                .thenReturn(Optional.of(existingDriver));

        // Act
        Driver result = driverService.getDriver(driverId);

        // Assert
        assertNotNull(result);
        assertEquals(driverId, result.getId());
        assertEquals("Rahul", result.getName());
        assertEquals("9195550101", result.getPhone());

        verify(driverRepository).findById(driverId);
    }

    @Test
    void shouldThrowExceptionWhenDriverDoesNotExist() { //Missing driver returns exception

        // Arrange
        UUID driverId = UUID.randomUUID();

        when(driverRepository.findById(driverId))
                .thenReturn(Optional.empty());

        // Act and Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> driverService.getDriver(driverId)
        );

        assertEquals(
                "Driver not found: " + driverId,
                exception.getMessage()
        );

        verify(driverRepository).findById(driverId);
    }
}
