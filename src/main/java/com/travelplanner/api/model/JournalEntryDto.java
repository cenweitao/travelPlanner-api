package com.travelplanner.api.model;

public record JournalEntryDto(
        String id,
        String date,
        String title,
        String placeName,
        String moodSymbol,
        String content
) {
}
