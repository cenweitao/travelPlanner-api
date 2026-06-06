package com.travelplanner.api.repository;

import com.travelplanner.api.model.JournalEntryDto;
import com.travelplanner.api.model.PackingItemDto;
import com.travelplanner.api.model.PlaceDto;
import com.travelplanner.api.model.PlaceStorySectionDto;
import com.travelplanner.api.model.ThemeRouteDto;
import com.travelplanner.api.model.TransportTicketDto;
import com.travelplanner.api.model.TripDayDto;
import com.travelplanner.api.model.TripDto;
import com.travelplanner.api.model.TripStopDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class TravelRepository {
    private final JdbcTemplate jdbcTemplate;

    public TravelRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<PlaceDto> findPlaces(String city, String category, String queryText) {
        StringBuilder sql = new StringBuilder("""
                SELECT id, name, city, image_url, category, summary, detail,
                       open_hours, recommended_duration, address, rating, latitude, longitude
                FROM places
                WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();

        if (city != null && !city.isBlank()) {
            sql.append(" AND city = ?");
            params.add(city);
        }
        if (category != null && !category.isBlank()) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        if (queryText != null && !queryText.isBlank()) {
            sql.append(" AND (LOWER(name) LIKE ? OR LOWER(city) LIKE ? OR LOWER(summary) LIKE ?)");
            String likeValue = "%" + queryText.toLowerCase() + "%";
            params.add(likeValue);
            params.add(likeValue);
            params.add(likeValue);
        }

        sql.append(" ORDER BY rating DESC, name ASC");

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql.toString(), params.toArray());
        return rows.stream().map(this::mapPlace).toList();
    }

    public PlaceDto findPlaceById(String placeId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT id, name, city, image_url, category, summary, detail,
                       open_hours, recommended_duration, address, rating, latitude, longitude
                FROM places
                WHERE id = ?
                """, placeId);

        if (rows.isEmpty()) {
            return null;
        }
        return mapPlace(rows.get(0));
    }

    public List<ThemeRouteDto> findThemeRoutes() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT id, name, tagline, system_image
                FROM theme_routes
                ORDER BY name ASC
                """);

        return rows.stream()
                .map(row -> new ThemeRouteDto(
                        asString(row.get("id")),
                        asString(row.get("name")),
                        asString(row.get("tagline")),
                        asString(row.get("system_image")),
                        queryStringList("""
                                SELECT place_id
                                FROM theme_route_places
                                WHERE theme_route_id = ?
                                ORDER BY sort_order ASC
                                """, asString(row.get("id")))))
                .toList();
    }

    public ThemeRouteDto findThemeRouteById(String routeId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT id, name, tagline, system_image
                FROM theme_routes
                WHERE id = ?
                """, routeId);

        if (rows.isEmpty()) {
            return null;
        }

        Map<String, Object> row = rows.get(0);
        return new ThemeRouteDto(
                asString(row.get("id")),
                asString(row.get("name")),
                asString(row.get("tagline")),
                asString(row.get("system_image")),
                queryStringList("""
                        SELECT place_id
                        FROM theme_route_places
                        WHERE theme_route_id = ?
                        ORDER BY sort_order ASC
                        """, routeId));
    }

    public TripDto findCurrentTrip() {
        List<Map<String, Object>> tripRows = jdbcTemplate.queryForList("""
                SELECT id, title, destination, date_range, budget_note
                FROM trips
                ORDER BY id ASC
                LIMIT 1
                """);
        if (tripRows.isEmpty()) {
            return null;
        }

        Map<String, Object> tripRow = tripRows.get(0);
        String tripId = asString(tripRow.get("id"));

        List<Map<String, Object>> dayRows = jdbcTemplate.queryForList("""
                SELECT id, day_number, title, weather
                FROM trip_days
                WHERE trip_id = ?
                ORDER BY day_number ASC
                """, tripId);

        List<TripDayDto> days = dayRows.stream()
                .map(day -> {
                    String dayId = asString(day.get("id"));
                    List<Map<String, Object>> stopRows = jdbcTemplate.queryForList("""
                            SELECT id, place_id, period, note
                            FROM trip_stops
                            WHERE day_id = ?
                            ORDER BY sort_order ASC
                            """, dayId);

                    List<TripStopDto> stops = stopRows.stream()
                            .map(stop -> new TripStopDto(
                                    asString(stop.get("id")),
                                    asString(stop.get("place_id")),
                                    asString(stop.get("period")),
                                    asString(stop.get("note"))))
                            .toList();

                    return new TripDayDto(
                            dayId,
                            asInt(day.get("day_number")),
                            asString(day.get("title")),
                            asString(day.get("weather")),
                            stops);
                })
                .toList();

        return new TripDto(
                tripId,
                asString(tripRow.get("title")),
                asString(tripRow.get("destination")),
                asString(tripRow.get("date_range")),
                asString(tripRow.get("budget_note")),
                days);
    }

    public List<PackingItemDto> findPackingItems() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT id, title, category, is_packed
                FROM packing_items
                ORDER BY category ASC, id ASC
                """);

        return rows.stream()
                .map(row -> new PackingItemDto(
                        asString(row.get("id")),
                        asString(row.get("title")),
                        asString(row.get("category")),
                        asBoolean(row.get("is_packed"))))
                .toList();
    }

    public int updatePackingItem(String itemId, boolean packed) {
        return jdbcTemplate.update("UPDATE packing_items SET is_packed = ? WHERE id = ?", packed, itemId);
    }

    public List<JournalEntryDto> findJournalEntries() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT id, created_at, title, place_name, mood_symbol, content
                FROM journal_entries
                ORDER BY created_at DESC
                """);

        return rows.stream()
                .map(this::mapJournalEntry)
                .toList();
    }

    public JournalEntryDto createJournalEntry(String title, String placeName, String moodSymbol, String content) {
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        jdbcTemplate.update("""
                INSERT INTO journal_entries (id, created_at, title, place_name, mood_symbol, content)
                VALUES (?, ?, ?, ?, ?, ?)
                """, id, Timestamp.valueOf(now), title, placeName, moodSymbol, content);

        return new JournalEntryDto(
                id,
                now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                title,
                placeName,
                moodSymbol,
                content);
    }

    public List<TransportTicketDto> findTickets(String type, String origin, String destination, LocalDate departureDate) {
        StringBuilder sql = new StringBuilder("""
                SELECT id, type, number, provider, origin, destination, departure_date,
                       departure_time, arrival_time, duration, price, seat_info, remaining_count
                FROM transport_tickets
                WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();

        if (type != null && !type.isBlank()) {
            sql.append(" AND type = ?");
            params.add(type);
        }
        if (origin != null && !origin.isBlank()) {
            sql.append(" AND origin = ?");
            params.add(origin);
        }
        if (destination != null && !destination.isBlank()) {
            sql.append(" AND destination = ?");
            params.add(destination);
        }
        if (departureDate != null) {
            sql.append(" AND departure_date = ?");
            params.add(Date.valueOf(departureDate));
        }

        sql.append(" ORDER BY price ASC, departure_time ASC");

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql.toString(), params.toArray());
        return rows.stream().map(this::mapTicket).toList();
    }

    public List<String> findFavoritePlaceIds(String userKey) {
        return queryStringList("""
                SELECT place_id
                FROM favorite_places
                WHERE user_key = ?
                ORDER BY place_id ASC
                """, userKey);
    }

    public void addFavorite(String userKey, String placeId) {
        jdbcTemplate.update("""
                INSERT INTO favorite_places (user_key, place_id)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE place_id = VALUES(place_id)
                """, userKey, placeId);
    }

    public void removeFavorite(String userKey, String placeId) {
        jdbcTemplate.update("DELETE FROM favorite_places WHERE user_key = ? AND place_id = ?", userKey, placeId);
    }

    private PlaceDto mapPlace(Map<String, Object> row) {
        String placeId = asString(row.get("id"));

        return new PlaceDto(
                placeId,
                asString(row.get("name")),
                asString(row.get("city")),
                asString(row.get("image_url")),
                queryStringList("""
                        SELECT image_url
                        FROM place_gallery_images
                        WHERE place_id = ?
                        ORDER BY sort_order ASC
                        """, placeId),
                asString(row.get("category")),
                asString(row.get("summary")),
                asString(row.get("detail")),
                jdbcTemplate.query("""
                                SELECT id, title, body
                                FROM place_story_sections
                                WHERE place_id = ?
                                ORDER BY sort_order ASC
                                """, (rs, rowNum) -> new PlaceStorySectionDto(
                                rs.getString("id"),
                                rs.getString("title"),
                                rs.getString("body")),
                        placeId),
                asString(row.get("open_hours")),
                asString(row.get("recommended_duration")),
                asString(row.get("address")),
                asDouble(row.get("rating")),
                asDouble(row.get("latitude")),
                asDouble(row.get("longitude")),
                queryStringList("""
                        SELECT tag_text
                        FROM place_tags
                        WHERE place_id = ?
                        ORDER BY sort_order ASC
                        """, placeId),
                queryStringList("""
                        SELECT tip_text
                        FROM place_tips
                        WHERE place_id = ?
                        ORDER BY sort_order ASC
                        """, placeId),
                queryStringList("""
                        SELECT transit_text
                        FROM place_nearby_transit
                        WHERE place_id = ?
                        ORDER BY sort_order ASC
                        """, placeId));
    }

    private JournalEntryDto mapJournalEntry(Map<String, Object> row) {
        Timestamp createdAt = (Timestamp) row.get("created_at");
        return new JournalEntryDto(
                asString(row.get("id")),
                createdAt.toLocalDateTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                asString(row.get("title")),
                asString(row.get("place_name")),
                asString(row.get("mood_symbol")),
                asString(row.get("content"))
        );
    }

    private TransportTicketDto mapTicket(Map<String, Object> row) {
        Date departureDate = (Date) row.get("departure_date");
        return new TransportTicketDto(
                asString(row.get("id")),
                asString(row.get("type")),
                asString(row.get("number")),
                asString(row.get("provider")),
                asString(row.get("origin")),
                asString(row.get("destination")),
                departureDate.toLocalDate().toString(),
                asString(row.get("departure_time")),
                asString(row.get("arrival_time")),
                asString(row.get("duration")),
                asInt(row.get("price")),
                asString(row.get("seat_info")),
                asInt(row.get("remaining_count"))
        );
    }

    private List<String> queryStringList(String sql, Object... args) {
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString(1), args);
    }

    private String asString(Object value) {
        return value == null ? null : value.toString();
    }

    private double asDouble(Object value) {
        if (value instanceof BigDecimal decimal) {
            return decimal.doubleValue();
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        return Double.parseDouble(value.toString());
    }

    private int asInt(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(value.toString());
    }

    private boolean asBoolean(Object value) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        if (value instanceof Number number) {
            return number.intValue() != 0;
        }
        return Boolean.parseBoolean(value.toString());
    }
}
