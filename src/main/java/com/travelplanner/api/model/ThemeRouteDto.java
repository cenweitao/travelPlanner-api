package com.travelplanner.api.model;

import java.util.List;

public record ThemeRouteDto(
        String id,
        String name,
        String tagline,
        String systemImage,
        List<String> placeIds
) {
}
