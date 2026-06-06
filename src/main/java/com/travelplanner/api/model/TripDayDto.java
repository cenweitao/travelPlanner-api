package com.travelplanner.api.model;

import java.util.List;

public record TripDayDto(
        String id,
        int dayNumber,
        String title,
        String weather,
        List<TripStopDto> stops
) {
}
