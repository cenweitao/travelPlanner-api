package com.travelplanner.api.model;

public record TransportTicketDto(
        String id,
        String type,
        String number,
        String provider,
        String origin,
        String destination,
        String departureDate,
        String departureTime,
        String arrivalTime,
        String duration,
        int price,
        String seatInfo,
        int remainingCount
) {
}
