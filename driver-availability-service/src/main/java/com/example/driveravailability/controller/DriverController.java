package com.example.driveravailability.controller;

import com.example.driveravailability.dto.DriverResponse;
import com.example.driveravailability.entity.Driver;
import com.example.driveravailability.service.DriverService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DriverResponse registerDriver(@Valid @RequestBody RegisterDriverRequest request) {
        Driver driver = driverService.registerDriver(
                request.name(),
                request.phone()
        );

        return toResponse(driver);
    }

    @GetMapping("/{id}")
    public DriverResponse getDriver(@PathVariable UUID id) {
        Driver driver = driverService.getDriver(id);

        return toResponse(driver);
    }

    private DriverResponse toResponse(Driver driver) {
        return new DriverResponse(
                driver.getId(),
                driver.getName(),
                driver.getPhone(),
                driver.getStatus(),
                driver.getCreatedAt()
        );
    }

    public record RegisterDriverRequest(

        @NotBlank(message = "Driver name is required")
        String name,

        @NotBlank(message = "Phone number is required")
        @Pattern(
                regexp = "^[0-9]{10}$",
                message = "Phone number must contain exactly 10 digits"
        )
        String phone

) {}
}
