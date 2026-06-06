package com.travelplanner.api.model;

public record PackingItemDto(
        String id,
        String title,
        String category,
        boolean packed
) {
}
