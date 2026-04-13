package com.seating.ports.in.command;

// package com.seating.application.port.in.command

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class CreateEventCommand {
    String       name;
    String       organizerId;
    String       organizationId;       // nullable
    String       imageRef;             // nullable
    Instant beginDate;
    Instant      endDate;
    Instant      salesStart;           // nullable
    Instant      salesEnd;             // nullable
    String       status;
    PlaceData    place;

    @Value
    @Builder
    public static class PlaceData {
        String name;
        String city;
        String street;
        String building;               // nullable
        String schemaRef;
    }
}
