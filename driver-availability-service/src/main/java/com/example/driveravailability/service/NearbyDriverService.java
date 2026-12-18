package com.example.driveravailability.service;

import com.example.driveravailability.dto.NearbyDriverResponse;
import com.example.driveravailability.repository.NearbyDriverRepository;
import org.springframework.beans.factory.annotation.Value;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.util.List;

@Service
public class NearbyDriverService {

    @Value("${driver.location.max-age-seconds:60}")
    private long maxLocationAgeSeconds;
    private static final BigDecimal MIN_LATITUDE = BigDecimal.valueOf(-90);
    private static final BigDecimal MAX_LATITUDE = BigDecimal.valueOf(90);
    private static final BigDecimal MIN_LONGITUDE = BigDecimal.valueOf(-180);
    private static final BigDecimal MAX_LONGITUDE = BigDecimal.valueOf(180);
    private static final BigDecimal MAX_RADIUS_KM = BigDecimal.valueOf(50);

    private final NearbyDriverRepository nearbyDriverRepository;
    
    public NearbyDriverService(NearbyDriverRepository nearbyDriverRepository) {
        this.nearbyDriverRepository = nearbyDriverRepository;
    }
    
    @Transactional(readOnly = true)
    public List<NearbyDriverResponse> findNearbyDrivers(
            BigDecimal latitude,
            BigDecimal longitude,
            BigDecimal radiusKm,
            int limit) {

        if (latitude == null
                || latitude.compareTo(MIN_LATITUDE) < 0
                || latitude.compareTo(MAX_LATITUDE) > 0) {
            throw new IllegalArgumentException(
                    "Latitude must be between -90 and 90"
            );
        }

        if (longitude == null
                || longitude.compareTo(MIN_LONGITUDE) < 0
                || longitude.compareTo(MAX_LONGITUDE) > 0) {
            throw new IllegalArgumentException(
                    "Longitude must be between -180 and 180"
            );
        }

        if (radiusKm == null
                || radiusKm.compareTo(BigDecimal.ZERO) <= 0
                || radiusKm.compareTo(MAX_RADIUS_KM) > 0) {
            throw new IllegalArgumentException(
                    "Radius must be greater than 0 and no more than 50 km"
            );
        }

        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Limit must be between 1 and 100"
            );
        }

        double radiusMeters = radiusKm
                .multiply(BigDecimal.valueOf(1000))
                .doubleValue();

        LocalDateTime cutoffTime =
                LocalDateTime.now().minusSeconds(maxLocationAgeSeconds);

        return nearbyDriverRepository.findNearbyAvailableDrivers(
                latitude,
                longitude,
                radiusMeters,
                limit,
                cutoffTime
        );
    }
}
