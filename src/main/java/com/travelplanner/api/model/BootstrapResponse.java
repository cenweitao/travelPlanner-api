package com.travelplanner.api.model;

import java.util.List;

public record BootstrapResponse(
        List<PlaceDto> places,
        List<String> favoritePlaceIds,
        TripDto trip,
        List<PackingItemDto> packingItems,
        List<JournalEntryDto> journalEntries,
        List<TransportTicketDto> transportTickets,
        List<ThemeRouteDto> themeRoutes
) {
}
