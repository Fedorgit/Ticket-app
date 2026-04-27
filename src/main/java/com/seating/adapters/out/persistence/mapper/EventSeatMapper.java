package com.seating.adapters.out.persistence.mapper;

import com.seating.adapters.out.dto.event.EventSeatInfoDto;
import com.seating.adapters.out.persistence.entity.event.EventSeat;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EventSeatMapper {

    @Mapping(source = "seat.section",       target = "section")
    @Mapping(source = "seat.rowNumber",     target = "rowNumber")
    @Mapping(source = "seat.seatNumber",    target = "seatNumber")
    @Mapping(source = "seat.category.name", target = "category")
    @Mapping(source = "ticketType.name",    target = "ticketType")
    @Mapping(target = "status",             ignore = true)
    EventSeatInfoDto toDto(EventSeat eventSeat);
}