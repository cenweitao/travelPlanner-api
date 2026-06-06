package com.travelplanner.api.model;

import java.util.List;

public record TripDto(
        String id,
        String title,
        String destination,
        String dateRange,
        String budgetNote,
        List<TripDayDto> days
) {
}
