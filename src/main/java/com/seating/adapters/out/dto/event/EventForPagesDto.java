package com.seating.adapters.out.dto.event;

import com.seating.adapters.out.dto.organization.OrganizationForPagesDto;
import com.seating.adapters.out.dto.place.PlaceForPagesDto;
import com.seating.adapters.out.dto.user.UserOrganizerDto;
import lombok.Data;

import java.time.Instant;

@Data
public class EventForPagesDto {
    private String id;
    private String name;
    private UserOrganizerDto organizer;
    private OrganizationForPagesDto organization;
    private String imageRef;
    private Instant beginDate;
    private Instant endDate;
    private Instant salesStart;
    private Instant salesEnd;
    private String status;
    private PlaceForPagesDto place;
}
