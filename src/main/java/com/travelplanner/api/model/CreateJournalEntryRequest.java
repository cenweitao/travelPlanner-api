package com.travelplanner.api.model;

import jakarta.validation.constraints.NotBlank;

public record CreateJournalEntryRequest(
        @NotBlank String title,
        @NotBlank String placeName,
        @NotBlank String moodSymbol,
        @NotBlank String content
) {
}
