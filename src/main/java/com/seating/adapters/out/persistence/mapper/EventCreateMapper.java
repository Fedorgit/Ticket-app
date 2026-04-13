package com.seating.adapters.out.persistence.mapper;

import com.seating.adapters.out.persistence.entity.event.Event;
import com.seating.adapters.out.persistence.entity.event.EventStatus;
import com.seating.adapters.out.persistence.entity.organization.Organization;
import com.seating.adapters.out.persistence.entity.place.Place;
import com.seating.adapters.out.persistence.entity.user.User;
import com.seating.ports.in.command.CreateEventCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EventCreateMapper {

    @Mapping(target = "id",           expression = "java(java.util.UUID.randomUUID().toString())")
    @Mapping(target = "name",         source = "command.name")
    @Mapping(target = "organizer",    source = "organizer")
    @Mapping(target = "organization", source = "organization")
    @Mapping(target = "imageRef",     source = "command.imageRef")
    @Mapping(target = "beginDate",    source = "command.beginDate")
    @Mapping(target = "endDate",      source = "command.endDate")
    @Mapping(target = "salesStart",   source = "command.salesStart")
    @Mapping(target = "salesEnd",     source = "command.salesEnd")
    @Mapping(target = "status",       source = "status")
    @Mapping(target = "place",        source = "place")
    Event toEntity(CreateEventCommand command,
                   User organizer,
                   Organization organization,
                   EventStatus status,
                   Place place);

    @Mapping(target = "id",        ignore = true)
    @Mapping(target = "schemaRef", source = "schemaRef")
    Place toPlaceEntity(CreateEventCommand.PlaceData placeData);
}
