
package com.example.driveravailability.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;//database columns are DECIMAL(10,7). Using Java BigDecimal matches that precision and avoids some floating-point rounding issues.
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "driver_locations", schema = "driver_availability")
public class DriverLocation {

    @Id
    private UUID driverId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "driver_id")
    private Driver driver;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected DriverLocation() {
        // Required by JPA
    }

    public DriverLocation(Driver driver, BigDecimal latitude, BigDecimal longitude) {
        this.driver = driver;
        this.driverId = driver.getId();
        updateLocation(latitude, longitude);
    }

    public UUID getDriverId() {
        return driverId;
    }

    public Driver getDriver() {
        return driver;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void updateLocation(BigDecimal latitude, BigDecimal longitude) {
        if (latitude == null || latitude.compareTo(BigDecimal.valueOf(-90)) < 0
                || latitude.compareTo(BigDecimal.valueOf(90)) > 0) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }

        if (longitude == null || longitude.compareTo(BigDecimal.valueOf(-180)) < 0
                || longitude.compareTo(BigDecimal.valueOf(180)) > 0) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }

        this.latitude = latitude;
        this.longitude = longitude;
        this.updatedAt = LocalDateTime.now();
    }
}
