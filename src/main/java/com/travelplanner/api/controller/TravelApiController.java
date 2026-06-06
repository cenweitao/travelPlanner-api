package com.travelplanner.api.controller;

import com.travelplanner.api.model.BootstrapResponse;
import com.travelplanner.api.model.CreateJournalEntryRequest;
import com.travelplanner.api.model.JournalEntryDto;
import com.travelplanner.api.model.PackingItemDto;
import com.travelplanner.api.model.PlaceDto;
import com.travelplanner.api.model.ThemeRouteDto;
import com.travelplanner.api.model.TransportTicketDto;
import com.travelplanner.api.model.TripDto;
import com.travelplanner.api.model.UpdatePackingItemRequest;
import com.travelplanner.api.repository.TravelRepository;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class TravelApiController {
    private final TravelRepository repository;

    public TravelApiController(TravelRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/bootstrap")
    public BootstrapResponse bootstrap(@RequestParam(defaultValue = "demo-user") String userKey) {
        return new BootstrapResponse(
                repository.findPlaces(null, null, null),
                repository.findFavoritePlaceIds(userKey),
                requiredTrip(),
                repository.findPackingItems(),
                repository.findJournalEntries(),
                repository.findTickets(null, null, null, null),
                repository.findThemeRoutes()
        );
    }

    @GetMapping("/places")
    public List<PlaceDto> places(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String category,
            @RequestParam(required = false, name = "q") String queryText) {
        return repository.findPlaces(city, category, queryText);
    }

    @GetMapping("/places/{placeId}")
    public PlaceDto placeDetail(@PathVariable String placeId) {
        PlaceDto place = repository.findPlaceById(placeId);
        if (place == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Place not found");
        }
        return place;
    }

    @GetMapping("/theme-routes")
    public List<ThemeRouteDto> themeRoutes() {
        return repository.findThemeRoutes();
    }

    @GetMapping("/theme-routes/{routeId}")
    public ThemeRouteDto themeRoute(@PathVariable String routeId) {
        ThemeRouteDto route = repository.findThemeRouteById(routeId);
        if (route == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Theme route not found");
        }
        return route;
    }

    @GetMapping("/trips/current")
    public TripDto currentTrip() {
        return requiredTrip();
    }

    @GetMapping("/packing-items")
    public List<PackingItemDto> packingItems() {
        return repository.findPackingItems();
    }

    @PatchMapping("/packing-items/{itemId}")
    public Map<String, Object> updatePackingItem(@PathVariable String itemId, @RequestBody UpdatePackingItemRequest request) {
        int updated = repository.updatePackingItem(itemId, request.packed());
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Packing item not found");
        }
        return Map.of("success", true, "itemId", itemId, "packed", request.packed());
    }

    @GetMapping("/journal-entries")
    public List<JournalEntryDto> journalEntries() {
        return repository.findJournalEntries();
    }

    @PostMapping("/journal-entries")
    @ResponseStatus(HttpStatus.CREATED)
    public JournalEntryDto createJournalEntry(@RequestBody @Valid CreateJournalEntryRequest request) {
        return repository.createJournalEntry(
                request.title(),
                request.placeName(),
                request.moodSymbol(),
                request.content()
        );
    }

    @GetMapping("/tickets")
    public List<TransportTicketDto> tickets(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate departureDate) {
        return repository.findTickets(type, origin, destination, departureDate);
    }

    @GetMapping("/favorites")
    public List<String> favorites(@RequestParam(defaultValue = "demo-user") String userKey) {
        return repository.findFavoritePlaceIds(userKey);
    }

    @PostMapping("/favorites/{placeId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> addFavorite(
            @PathVariable String placeId,
            @RequestParam(defaultValue = "demo-user") String userKey) {
        ensurePlaceExists(placeId);
        repository.addFavorite(userKey, placeId);
        return Map.of("success", true, "userKey", userKey, "placeId", placeId);
    }

    @DeleteMapping("/favorites/{placeId}")
    public Map<String, Object> removeFavorite(
            @PathVariable String placeId,
            @RequestParam(defaultValue = "demo-user") String userKey) {
        repository.removeFavorite(userKey, placeId);
        return Map.of("success", true, "userKey", userKey, "placeId", placeId);
    }

    private TripDto requiredTrip() {
        TripDto trip = repository.findCurrentTrip();
        if (trip == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found");
        }
        return trip;
    }

    private void ensurePlaceExists(String placeId) {
        if (repository.findPlaceById(placeId) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Place not found");
        }
    }
}
