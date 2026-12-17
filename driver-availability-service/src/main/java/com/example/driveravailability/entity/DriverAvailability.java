
package com.example.driveravailability.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "driver_availability", schema = "driver_availability")
public class DriverAvailability {

    @Id
    private UUID driverId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "driver_id")
    private Driver driver;

    @Column(name = "is_online", nullable = false)
    private boolean online = false;

    @Column(name = "is_available", nullable = false)
    private boolean available = false;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected DriverAvailability() {
        // Required by JPA
    }

    public DriverAvailability(Driver driver) {
        this.driver = driver;
        this.driverId = driver.getId();
        this.online = false;
        this.available = false;
        this.updatedAt = LocalDateTime.now();
    }

    public UUID getDriverId() {
        return driverId;
    }

    public Driver getDriver() {
        return driver;
    }

    public boolean isOnline() {
        return online;
    }

    public boolean isAvailable() {
        return available;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void goOnline() {
        this.online = true;
        this.available = true;
        this.updatedAt = LocalDateTime.now();
    }

    public void goOffline() {
        this.online = false;
        this.available = false;
        this.updatedAt = LocalDateTime.now();
    }

    public void markUnavailable() {
        this.available = false;
        this.updatedAt = LocalDateTime.now();
    }

    public void markAvailable() {
        if (!this.online) {
            throw new IllegalStateException(
                "Driver must be online before becoming available"
            );
        }

        this.available = true;
        this.updatedAt = LocalDateTime.now();
    }
}
