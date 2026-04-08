package com.seating.adapters.out.persistence.mapper;

import com.seating.adapters.out.dto.event.EventDto;
import com.seating.adapters.out.dto.event.EventForPagesDto;
import com.seating.adapters.out.dto.organization.OrganizationDto;
import com.seating.adapters.out.dto.organization.OrganizationForPagesDto;
import com.seating.adapters.out.dto.place.PlaceForPagesDto;
import com.seating.adapters.out.dto.user.UserOrganizerDto;
import com.seating.adapters.out.persistence.entity.event.Event;
import com.seating.adapters.out.persistence.entity.organization.Organization;
import com.seating.adapters.out.persistence.entity.place.Place;
import com.seating.adapters.out.persistence.entity.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EventMapper {

    @Mapping(target = "status",       source = "status.name")
    @Mapping(target = "organizer",    source = "organizer")
    @Mapping(target = "organization", source = "organization")
    @Mapping(target = "place",        source = "place")
    EventForPagesDto toDtoForPages(Event event);

    @Mapping(target = "status", source = "status.name")
    @Mapping(target = "organizer", source = "organizer")
    @Mapping(target = "organizationDto", source = "organization")
    @Mapping(target = "placeDto", source = "place")
    EventDto toDto(Event event);

    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName",  source = "lastName")
    UserOrganizerDto toUserOrganizerDto(User user);

    @Mapping(target = "name", source = "name")
    OrganizationForPagesDto toOrganizationForPagesDto(Organization organization);

    PlaceForPagesDto toPlaceDto(Place place);

    OrganizationDto toOrganizationDto(Organization organization);
}