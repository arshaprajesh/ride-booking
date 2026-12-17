
-- 1. Store driver information
CREATE TABLE drivers (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_driver_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED'))
);

-- 2. Store driver availability
CREATE TABLE driver_availability (
    driver_id UUID PRIMARY KEY,
    is_online BOOLEAN NOT NULL DEFAULT FALSE,
    is_available BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_availability_driver
        FOREIGN KEY (driver_id) REFERENCES drivers(id),

    CONSTRAINT chk_available_requires_online
        CHECK (is_available = FALSE OR is_online = TRUE)
);

-- 3. Store driver's latest location
CREATE TABLE driver_locations (
    driver_id UUID PRIMARY KEY,
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_location_driver
        FOREIGN KEY (driver_id) REFERENCES drivers(id),

    CONSTRAINT chk_latitude
        CHECK (latitude BETWEEN -90 AND 90),

    CONSTRAINT chk_longitude
        CHECK (longitude BETWEEN -180 AND 180)
);

-- Index to find available drivers efficiently
CREATE INDEX idx_driver_availability_available
    ON driver_availability (is_available)
    WHERE is_available = TRUE;
