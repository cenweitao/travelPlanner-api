package com.travelplanner.api.model;

import java.util.List;

public record PlaceDto(
        String id,
        String name,
        String city,
        String imageUrl,
        List<String> galleryImageUrls,
        String category,
        String summary,
        String detail,
        List<PlaceStorySectionDto> storySections,
        String openHours,
        String recommendedDuration,
        String address,
        double rating,
        double latitude,
        double longitude,
        List<String> tags,
        List<String> tips,
        List<String> nearbyTransit
) {
}
