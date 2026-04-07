package com.seating.adapters.out.dto.event;


import com.seating.adapters.out.dto.organization.OrganizationDto;
import com.seating.adapters.out.dto.place.PlaceDto;
import com.seating.adapters.out.persistence.entity.event.EventStatus;
import com.seating.adapters.out.persistence.entity.user.User;
import lombok.Data;

import java.time.Instant;

@Data
public class EventDto {
    private String name;
    private User organizer;
    private OrganizationDto organizationDto;
    private String imageRef;
    private Instant beginDate;
    private Instant endDate;
    private Instant salesStart;
    private Instant salesEnd;
    private EventStatus status;
    private PlaceDto placeDto;

}
