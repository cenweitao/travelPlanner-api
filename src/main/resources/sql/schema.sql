DROP TABLE IF EXISTS favorite_places;
DROP TABLE IF EXISTS theme_route_places;
DROP TABLE IF EXISTS theme_routes;
DROP TABLE IF EXISTS transport_tickets;
DROP TABLE IF EXISTS journal_entries;
DROP TABLE IF EXISTS packing_items;
DROP TABLE IF EXISTS trip_stops;
DROP TABLE IF EXISTS trip_days;
DROP TABLE IF EXISTS trips;
DROP TABLE IF EXISTS place_nearby_transit;
DROP TABLE IF EXISTS place_tips;
DROP TABLE IF EXISTS place_tags;
DROP TABLE IF EXISTS place_story_sections;
DROP TABLE IF EXISTS place_gallery_images;
DROP TABLE IF EXISTS places;

CREATE TABLE places (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    city VARCHAR(60) NOT NULL,
    image_url VARCHAR(1000),
    category VARCHAR(40) NOT NULL,
    summary VARCHAR(255) NOT NULL,
    detail TEXT NOT NULL,
    open_hours VARCHAR(80) NOT NULL,
    recommended_duration VARCHAR(80) NOT NULL,
    address VARCHAR(255) NOT NULL,
    rating DECIMAL(3, 1) NOT NULL,
    latitude DECIMAL(10, 6) NOT NULL,
    longitude DECIMAL(10, 6) NOT NULL
);

CREATE TABLE place_gallery_images (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    place_id VARCHAR(36) NOT NULL,
    image_url VARCHAR(1000) NOT NULL,
    sort_order INT NOT NULL,
    CONSTRAINT fk_place_gallery FOREIGN KEY (place_id) REFERENCES places (id)
);

CREATE TABLE place_story_sections (
    id VARCHAR(36) PRIMARY KEY,
    place_id VARCHAR(36) NOT NULL,
    title VARCHAR(120) NOT NULL,
    body TEXT NOT NULL,
    sort_order INT NOT NULL,
    CONSTRAINT fk_place_story FOREIGN KEY (place_id) REFERENCES places (id)
);

CREATE TABLE place_tags (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    place_id VARCHAR(36) NOT NULL,
    tag_text VARCHAR(80) NOT NULL,
    sort_order INT NOT NULL,
    CONSTRAINT fk_place_tags FOREIGN KEY (place_id) REFERENCES places (id)
);

CREATE TABLE place_tips (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    place_id VARCHAR(36) NOT NULL,
    tip_text VARCHAR(255) NOT NULL,
    sort_order INT NOT NULL,
    CONSTRAINT fk_place_tips FOREIGN KEY (place_id) REFERENCES places (id)
);

CREATE TABLE place_nearby_transit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    place_id VARCHAR(36) NOT NULL,
    transit_text VARCHAR(255) NOT NULL,
    sort_order INT NOT NULL,
    CONSTRAINT fk_place_transit FOREIGN KEY (place_id) REFERENCES places (id)
);

CREATE TABLE trips (
    id VARCHAR(36) PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    destination VARCHAR(60) NOT NULL,
    date_range VARCHAR(80) NOT NULL,
    budget_note VARCHAR(255) NOT NULL
);

CREATE TABLE trip_days (
    id VARCHAR(36) PRIMARY KEY,
    trip_id VARCHAR(36) NOT NULL,
    day_number INT NOT NULL,
    title VARCHAR(120) NOT NULL,
    weather VARCHAR(80) NOT NULL,
    CONSTRAINT fk_trip_days FOREIGN KEY (trip_id) REFERENCES trips (id)
);

CREATE TABLE trip_stops (
    id VARCHAR(36) PRIMARY KEY,
    day_id VARCHAR(36) NOT NULL,
    place_id VARCHAR(36) NOT NULL,
    period VARCHAR(20) NOT NULL,
    note VARCHAR(255) NOT NULL,
    sort_order INT NOT NULL,
    CONSTRAINT fk_trip_stops_day FOREIGN KEY (day_id) REFERENCES trip_days (id),
    CONSTRAINT fk_trip_stops_place FOREIGN KEY (place_id) REFERENCES places (id)
);

CREATE TABLE packing_items (
    id VARCHAR(36) PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    is_packed BOOLEAN NOT NULL
);

CREATE TABLE journal_entries (
    id VARCHAR(36) PRIMARY KEY,
    created_at TIMESTAMP NOT NULL,
    title VARCHAR(120) NOT NULL,
    place_name VARCHAR(100) NOT NULL,
    mood_symbol VARCHAR(40) NOT NULL,
    content TEXT NOT NULL
);

CREATE TABLE transport_tickets (
    id VARCHAR(36) PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    number VARCHAR(30) NOT NULL,
    provider VARCHAR(80) NOT NULL,
    origin VARCHAR(60) NOT NULL,
    destination VARCHAR(60) NOT NULL,
    departure_date DATE NOT NULL,
    departure_time VARCHAR(10) NOT NULL,
    arrival_time VARCHAR(10) NOT NULL,
    duration VARCHAR(40) NOT NULL,
    price INT NOT NULL,
    seat_info VARCHAR(40) NOT NULL,
    remaining_count INT NOT NULL
);

CREATE TABLE theme_routes (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    tagline VARCHAR(160) NOT NULL,
    system_image VARCHAR(80) NOT NULL
);

CREATE TABLE theme_route_places (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    theme_route_id VARCHAR(36) NOT NULL,
    place_id VARCHAR(36) NOT NULL,
    sort_order INT NOT NULL,
    CONSTRAINT fk_route_place_route FOREIGN KEY (theme_route_id) REFERENCES theme_routes (id),
    CONSTRAINT fk_route_place_place FOREIGN KEY (place_id) REFERENCES places (id)
);

CREATE TABLE favorite_places (
    user_key VARCHAR(40) NOT NULL,
    place_id VARCHAR(36) NOT NULL,
    PRIMARY KEY (user_key, place_id),
    CONSTRAINT fk_favorite_place FOREIGN KEY (place_id) REFERENCES places (id)
);
