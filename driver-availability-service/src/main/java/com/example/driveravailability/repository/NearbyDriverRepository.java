
package com.example.driveravailability.repository;

import com.example.driveravailability.dto.NearbyDriverResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public class NearbyDriverRepository {

    private final JdbcTemplate jdbcTemplate;

    public NearbyDriverRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<NearbyDriverResponse> findNearbyAvailableDrivers(
            BigDecimal latitude,
            BigDecimal longitude,
            double radiusMeters,
            int limit,
            LocalDateTime cutoffTime) {

        String sql = """
                SELECT
                    d.id AS driver_id,
                    d.name,
                    dl.latitude,
                    dl.longitude,
                    public.ST_Distance(
                        dl.location,
                        public.ST_SetSRID(
                            public.ST_MakePoint(?, ?),
                            4326
                        )::public.geography
                    ) AS distance_meters
                FROM driver_availability.drivers d
                JOIN driver_availability.driver_availability da
                    ON da.driver_id = d.id
                JOIN driver_availability.driver_locations dl
                    ON dl.driver_id = d.id
                WHERE d.status = 'ACTIVE'
                  AND da.is_online = TRUE
                  AND da.is_available = TRUE
                  AND public.ST_DWithin(
                      dl.location,
                      public.ST_SetSRID(
                          public.ST_MakePoint(?, ?),
                          4326
                      )::public.geography,
                      ?
                  )
                  AND dl.updated_at >= ?
                ORDER BY distance_meters ASC
                LIMIT ?
                """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new NearbyDriverResponse(
                        rs.getObject("driver_id", UUID.class),
                        rs.getString("name"),
                        rs.getBigDecimal("latitude"),
                        rs.getBigDecimal("longitude"),
                        rs.getDouble("distance_meters")
                ),
                longitude.doubleValue(),
                latitude.doubleValue(),
                longitude.doubleValue(),
                latitude.doubleValue(),
                radiusMeters,
                cutoffTime,
                limit
        );
    }
}
