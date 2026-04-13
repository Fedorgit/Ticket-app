package com.seating.adapters.out.persistence.mapper;


import com.seating.adapters.out.dto.event.EventCreateDto;
import com.seating.adapters.out.dto.event.EventPatchDto;
import com.seating.adapters.out.dto.place.PlaceCreateDto;
import com.seating.ports.in.command.CreateEventCommand;
import com.seating.ports.in.command.EditEventCommand;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EventCommandMapper {

    @Mapping(target = "organizerId",    expression = "java(organizerId)")
    @Mapping(target = "organizationId", source = "dto.organizationId")
    @Mapping(target = "place",          source = "dto.place")
    CreateEventCommand toCommand(EventCreateDto dto, @Context String organizerId);

    CreateEventCommand.PlaceData toPlaceData(PlaceCreateDto dto);

    @Mapping(target = "eventId",     expression = "java(eventId)")
    @Mapping(target = "requesterId", expression = "java(requesterId)")
    EditEventCommand toPatchCommand(EventPatchDto dto,
                                    @Context String eventId,
                                    @Context String requesterId);
}
