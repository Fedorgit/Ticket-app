package com.seating.adapters.in.web.controller.controller.impl;

import com.seating.adapters.in.web.controller.controller.interfaces.IEvent;
import com.seating.adapters.out.dto.event.EventCreateDto;
import com.seating.adapters.out.dto.event.EventDto;
import com.seating.adapters.out.dto.event.EventForPagesDto;
import com.seating.adapters.out.dto.event.EventPatchDto;
import com.seating.adapters.out.persistence.mapper.EventCommandMapper;
import com.seating.ports.in.command.AddSeatsCommand;
import com.seating.ports.in.command.CreateEventCommand;
import com.seating.ports.in.command.EditEventCommand;
import com.seating.ports.in.interfaces.*;
import com.seating.ports.in.query.EventFilterQuery;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/event")
public class EventController implements IEvent {

    private final GetEventsPageUseCase getEventsPageUseCase;
    private final GetEventUseCase getEventUseCase;
    private final CreateEventUseCase createEventUseCase;
    private final EventCommandMapper commandMapper;
    private final EditEventUseCase editEventUseCase;
    private final AddSeatsUseCase addSeatsUseCase;

    private static final Map<String, String> SORT_FIELD_MAP = Map.of(
            "beginDate", "beginDate",
            "name",      "name",
            "city",      "place.city"
    );

    @Override
    public ResponseEntity<EventDto> getEvent(@RequestParam String id) {
        return ResponseEntity.ok(getEventUseCase.getEvent(id));
    }

    @Override
    public ResponseEntity<Page<EventForPagesDto>> getEventsPage(
            @RequestParam(defaultValue = "0")                          int page,
            @RequestParam(defaultValue = "20")                         int size,
            @RequestParam(defaultValue = "beginDate,asc")              String sort,
            @RequestParam(required = false)                            String status,
            @RequestParam(required = false)                            String city,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant fromDate,
            @RequestParam(required = false)                         String name
    ) {
        Pageable pageable  = buildPageable(page, size, sort);

        EventFilterQuery filter = EventFilterQuery.builder()
                .status(status)
                .city(city)
                .fromDate(fromDate)
                .name(name)
                .build();

        Page<EventForPagesDto> result = getEventsPageUseCase.getEventsPage(filter, pageable);
        return ResponseEntity.ok(result);
    }

    private Pageable buildPageable(int page, int size, String sortParam) {
        String[] parts = sortParam.split(",");
        String   alias = parts[0].trim();
        Sort.Direction dir = (parts.length > 1 && parts[1].trim().equalsIgnoreCase("desc"))
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        String field = SORT_FIELD_MAP.getOrDefault(alias, "beginDate");

        Sort sort = field.contains(".")
                ? JpaSort.unsafe(dir, field)
                : Sort.by(dir, field);

        return PageRequest.of(page, size, sort);
    }

    @Override
    public ResponseEntity<Map<String, String>> createEvent(
            @RequestBody @Valid EventCreateDto dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        String organizerId = jwt.getSubject();

        CreateEventCommand command = commandMapper.toCommand(dto, organizerId);

        String eventId = createEventUseCase.createEvent(command);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(eventId)
                .toUri();

        return ResponseEntity
                .created(location)
                .body(Map.of("id", eventId));
    }

    @Override
    @PatchMapping("/{eventId}")
    public ResponseEntity<Void> editEvent(
            @PathVariable String eventId,
            @RequestBody @Valid EventPatchDto dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        String requesterId = jwt.getSubject();

        EditEventCommand command = commandMapper.toPatchCommand(dto, eventId, requesterId);
        editEventUseCase.editEvent(command);

        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> addSeats(
            String id,
            com.seating.adapters.in.web.request.AddSeatsRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        addSeatsUseCase.addSeats(AddSeatsCommand.builder()
                .eventId(id)
                .requesterId(jwt.getSubject())
                .seats(request.getSeats().stream()
                        .map(item -> AddSeatsCommand.SeatItem.builder()
                                .section(item.getSection())
                                .rowNumber(item.getRowNumber())
                                .seatNumber(item.getSeatNumber())
                                .category(item.getCategory())
                                .ticketType(item.getTicketType())
                                .price(item.getPrice())
                                .currency(item.getCurrency())
                                .build())
                        .toList())
                .build());

        return ResponseEntity.ok().build();
    }
}
