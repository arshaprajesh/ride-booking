
package com.example.driveravailability.controller;

import com.example.driveravailability.entity.Driver;
import com.example.driveravailability.service.DriverService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.example.driveravailability.exception.GlobalExceptionHandler;
import com.example.driveravailability.exception.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;

import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class DriverControllerTest {

    @Mock
    private DriverService driverService;

    @InjectMocks
    private DriverController driverController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(driverController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }
    @Test
    void shouldRegisterDriverSuccessfully() throws Exception { // Test case to verify successful driver registration

        // Arrange
        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId,
                "Rahul",
                "9195550101"
        );

        when(driverService.registerDriver("Rahul", "9195550101"))
                .thenReturn(driver);

        // Act and Assert
        mockMvc.perform(post("/api/drivers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Rahul",
                                    "phone": "9195550101"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(driverId.toString()))
                .andExpect(jsonPath("$.name").value("Rahul"))
                .andExpect(jsonPath("$.phone").value("9195550101"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        // Verify
        verify(driverService).registerDriver("Rahul", "9195550101");
    }

    @Test
    void shouldRejectDriverWhenNameIsEmpty() throws Exception { // Test case to verify that an empty driver name is rejected

        // Arrange and Act
        mockMvc.perform(post("/api/drivers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "",
                                    "phone": "9195550101"
                                }
                                """))

                // Assert
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Driver name is required"));

        // Verify
        verifyNoInteractions(driverService);
    }
    @Test
    void shouldRejectDriverWhenPhoneNumberIsInvalid() throws Exception { // Test case to verify that an invalid phone number is rejected
        mockMvc.perform(post("/api/drivers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Rahul",
                                    "phone": "12345678"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Phone number must contain exactly 10 digits"));

        verifyNoInteractions(driverService);
    }

    @Test
    void shouldGetDriverSuccessfully() throws Exception {
        UUID driverId = UUID.randomUUID();
        Driver driver = new Driver(driverId, "Rahul", "9195550101");

        when(driverService.getDriver(driverId)).thenReturn(driver);

        mockMvc.perform(get("/api/drivers/{id}", driverId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(driverId.toString()))
                .andExpect(jsonPath("$.name").value("Rahul"))
                .andExpect(jsonPath("$.phone").value("9195550101"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(driverService).getDriver(driverId);
    }

    @Test
    void shouldReturnNotFoundWhenDriverDoesNotExist() throws Exception {
        UUID driverId = UUID.randomUUID();

        when(driverService.getDriver(driverId))
                .thenThrow(new ResourceNotFoundException("Driver not found: " + driverId));

        mockMvc.perform(get("/api/drivers/{id}", driverId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Driver not found: " + driverId));

        verify(driverService).getDriver(driverId);
    }
}
