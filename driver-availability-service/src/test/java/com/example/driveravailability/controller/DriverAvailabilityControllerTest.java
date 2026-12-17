
package com.example.driveravailability.controller;

import com.example.driveravailability.entity.Driver;
import com.example.driveravailability.entity.DriverAvailability;
import com.example.driveravailability.service.DriverAvailabilityService;
import com.example.driveravailability.exception.GlobalExceptionHandler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class DriverAvailabilityControllerTest {

    @Mock
    private DriverAvailabilityService availabilityService;

    @InjectMocks
    private DriverAvailabilityController availabilityController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(availabilityController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }
    @Test
    void shouldPutDriverOnlineSuccessfully() throws Exception { // Test case to verify successful transition of driver to online status

        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId, "Rahul", "9195550101"
        );

        DriverAvailability availability = new DriverAvailability(driver);
        availability.goOnline();

        when(availabilityService.goOnline(driverId))
                .thenReturn(availability);

        mockMvc.perform(put("/api/drivers/{driverId}/availability/online", driverId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driverId").value(driverId.toString()))
                .andExpect(jsonPath("$.online").value(true))
                .andExpect(jsonPath("$.available").value(true));

        verify(availabilityService).goOnline(driverId);
    }

    @Test
    void shouldPutDriverOfflineSuccessfully() throws Exception { // Test case to verify successful transition of driver to offline status

        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId, "Rahul", "9195550101"
        );

        DriverAvailability availability = new DriverAvailability(driver);
        availability.goOnline();
        availability.goOffline();

        when(availabilityService.goOffline(driverId))
                .thenReturn(availability);

        mockMvc.perform(put("/api/drivers/{driverId}/availability/offline", driverId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driverId").value(driverId.toString()))
                .andExpect(jsonPath("$.online").value(false))
                .andExpect(jsonPath("$.available").value(false));

        verify(availabilityService).goOffline(driverId);
    }

    @Test
    void shouldMarkDriverUnavailableSuccessfully() throws Exception { // Test case to verify successful marking of driver as unavailable

        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId, "Rahul", "9195550101"
        );

        DriverAvailability availability = new DriverAvailability(driver);
        availability.goOnline();
        availability.markUnavailable();

        when(availabilityService.markUnavailable(driverId))
                .thenReturn(availability);

        mockMvc.perform(put("/api/drivers/{driverId}/availability/unavailable", driverId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driverId").value(driverId.toString()))
                .andExpect(jsonPath("$.online").value(true))
                .andExpect(jsonPath("$.available").value(false));

        verify(availabilityService).markUnavailable(driverId);
    }

    @Test
    void shouldMarkDriverAvailableSuccessfully() throws Exception { // Test case to verify successful marking of driver as available

        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId, "Rahul", "9195550101"
        );

        DriverAvailability availability = new DriverAvailability(driver);
        availability.goOnline();
        availability.markUnavailable();
        availability.markAvailable();

        when(availabilityService.markAvailable(driverId))
                .thenReturn(availability);

        mockMvc.perform(put("/api/drivers/{driverId}/availability/available", driverId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driverId").value(driverId.toString()))
                .andExpect(jsonPath("$.online").value(true))
                .andExpect(jsonPath("$.available").value(true));

        verify(availabilityService).markAvailable(driverId);
    }

    @Test
    void shouldGetDriverAvailabilitySuccessfully() throws Exception { // Test case to verify successful retrieval of driver availability status

        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId, "Rahul", "9195550101"
        );

        DriverAvailability availability = new DriverAvailability(driver);
        availability.goOnline();

        when(availabilityService.getAvailability(driverId))
                .thenReturn(availability);

        mockMvc.perform(get("/api/drivers/{driverId}/availability", driverId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driverId").value(driverId.toString()))
                .andExpect(jsonPath("$.online").value(true))
                .andExpect(jsonPath("$.available").value(true));

        verify(availabilityService).getAvailability(driverId);
    }
}
