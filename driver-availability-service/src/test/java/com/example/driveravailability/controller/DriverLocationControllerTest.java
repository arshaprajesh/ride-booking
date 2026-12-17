
package com.example.driveravailability.controller;

import com.example.driveravailability.entity.Driver;
import com.example.driveravailability.entity.DriverLocation;
import com.example.driveravailability.service.DriverLocationService;
import com.example.driveravailability.exception.GlobalExceptionHandler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.example.driveravailability.exception.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class DriverLocationControllerTest {

    @Mock
    private DriverLocationService locationService;

    @InjectMocks
    private DriverLocationController locationController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(locationController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldUpdateDriverLocationSuccessfully() throws Exception { // Test case to verify successful update of driver location

        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId, "Rahul", "9195550101"
        );

        DriverLocation location = new DriverLocation(
                driver,
                new BigDecimal("35.7796"),
                new BigDecimal("-78.6382")
        );

        when(locationService.updateLocation(
                driverId,
                new BigDecimal("35.7796"),
                new BigDecimal("-78.6382")
        )).thenReturn(location);

        mockMvc.perform(put("/api/drivers/{driverId}/location", driverId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "latitude": 35.7796,
                                    "longitude": -78.6382
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driverId").value(driverId.toString()))
                .andExpect(jsonPath("$.latitude").value(35.7796))
                .andExpect(jsonPath("$.longitude").value(-78.6382));

        verify(locationService).updateLocation(
                driverId,
                new BigDecimal("35.7796"),
                new BigDecimal("-78.6382")
        );
    }
    @Test
    void shouldRejectLatitudeGreaterThan90() throws Exception { // Test case to verify that a latitude greater than 90 is rejected

        UUID driverId = UUID.randomUUID();

        mockMvc.perform(put("/api/drivers/{driverId}/location", driverId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "latitude": 120.0,
                                    "longitude": -78.6382
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Latitude must not exceed 90"));

        verifyNoInteractions(locationService);
    }

    @Test
    void shouldRejectLatitudeLessThanMinus90() throws Exception { // Test case to verify that a latitude less than -90 is rejected

        UUID driverId = UUID.randomUUID();

        mockMvc.perform(put("/api/drivers/{driverId}/location", driverId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "latitude": -120.0,
                                    "longitude": -78.6382
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Latitude must be at least -90"));

        verifyNoInteractions(locationService);
    }
    @Test
    void shouldRejectLongitudeGreaterThan180() throws Exception { // Test case to verify that a longitude greater than 180 is rejected

        UUID driverId = UUID.randomUUID();

        mockMvc.perform(put("/api/drivers/{driverId}/location", driverId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "latitude": 35.7796,
                                    "longitude": 200.0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Longitude must not exceed 180"));

        verifyNoInteractions(locationService);
    }
    @Test
    void shouldRejectLongitudeLessThanMinus180() throws Exception { // Test case to verify that a longitude less than -180 is rejected

        UUID driverId = UUID.randomUUID();

        mockMvc.perform(put("/api/drivers/{driverId}/location", driverId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "latitude": 35.7796,
                                    "longitude": -200.0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Longitude must be at least -180"));

        verifyNoInteractions(locationService);
    }
    @Test
    void shouldGetDriverLocationSuccessfully() throws Exception { // Test case to verify successful retrieval of driver location

        UUID driverId = UUID.randomUUID();

        Driver driver = new Driver(
                driverId, "Rahul", "9195550101"
        );

        DriverLocation location = new DriverLocation(
                driver,
                new BigDecimal("35.7796"),
                new BigDecimal("-78.6382")
        );

        when(locationService.getLocation(driverId))
                .thenReturn(location);

        mockMvc.perform(get("/api/drivers/{driverId}/location", driverId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driverId").value(driverId.toString()))
                .andExpect(jsonPath("$.latitude").value(35.7796))
                .andExpect(jsonPath("$.longitude").value(-78.6382));

        verify(locationService).getLocation(driverId);
    }

    @Test
    void shouldReturnNotFoundWhenDriverLocationDoesNotExist() throws Exception { // Test case to verify that a 404 Not Found is returned when the driver location does not exist

        UUID driverId = UUID.randomUUID();

        when(locationService.getLocation(driverId))
                .thenThrow(new ResourceNotFoundException(
                        "Driver location not found: " + driverId
                ));

        mockMvc.perform(get("/api/drivers/{driverId}/location", driverId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Driver location not found: " + driverId));

        verify(locationService).getLocation(driverId);
    }
}
