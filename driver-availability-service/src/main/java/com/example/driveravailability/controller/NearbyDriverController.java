package com.example.driveravailability.controller;

import com.example.driveravailability.dto.NearbyDriverResponse;
import com.example.driveravailability.service.NearbyDriverService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/drivers")
public class NearbyDriverController {

    private final NearbyDriverService nearbyDriverService;

    public NearbyDriverController(NearbyDriverService nearbyDriverService) {
        this.nearbyDriverService = nearbyDriverService;
    }

    @GetMapping("/nearby")
    public List<NearbyDriverResponse> findNearbyDrivers(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude,
            @RequestParam(defaultValue = "5") BigDecimal radiusKm,
            @RequestParam(defaultValue = "10") int limit) {

        return nearbyDriverService.findNearbyDrivers(
                latitude,
                longitude,
                radiusKm,
                limit
        );
    }
}
