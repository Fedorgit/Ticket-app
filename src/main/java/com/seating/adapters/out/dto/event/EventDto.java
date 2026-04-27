package com.seating.adapters.out.dto.event;


import com.seating.adapters.out.dto.organization.OrganizationDto;
import com.seating.adapters.out.dto.place.PlaceDto;
import com.seating.adapters.out.dto.user.UserDto;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class EventDto {
    private String id;
    private String name;
    private UserDto organizer;
    private OrganizationDto organizationDto;
    private String imageRef;
    private Instant beginDate;
    private Instant endDate;
    private Instant salesStart;
    private Instant salesEnd;
    private String status;
    private PlaceDto placeDto;
    private List<EventSeatInfoDto> seats;
}
