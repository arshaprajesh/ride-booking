-- Add a geographic point for each driver's latest location.

ALTER TABLE driver_locations
ADD COLUMN location public.geography(Point, 4326);

-- Populate spatial points from existing coordinates.
-- PostGIS uses X = longitude and Y = latitude.

UPDATE driver_locations
SET location = public.ST_SetSRID(
    public.ST_MakePoint(longitude, latitude),
    4326
)::public.geography;

-- Ensure every driver location has a spatial point.

ALTER TABLE driver_locations
ALTER COLUMN location SET NOT NULL;

-- Automatically synchronize the spatial point whenever
-- latitude or longitude is inserted or updated.

CREATE OR REPLACE FUNCTION sync_driver_location_geography()
RETURNS TRIGGER AS $$
BEGIN
    NEW.location := public.ST_SetSRID(
        public.ST_MakePoint(NEW.longitude, NEW.latitude),
        4326
    )::public.geography;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_sync_driver_location_geography
BEFORE INSERT OR UPDATE OF latitude, longitude
ON driver_locations
FOR EACH ROW
EXECUTE FUNCTION sync_driver_location_geography();

-- Create spatial index for nearby-driver searches.

CREATE INDEX idx_driver_locations_location
ON driver_locations
USING GIST (location public.gist_geography_ops);