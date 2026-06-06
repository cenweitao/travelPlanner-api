package com.travelplanner.api.model;

public record TripStopDto(
        String id,
        String placeId,
        String period,
        String note
) {
}
