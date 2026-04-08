package com.seating.adapters.in.web.controller.controller.impl;

import com.seating.adapters.in.web.controller.controller.interfaces.IEvent;
import com.seating.adapters.out.dto.event.EventDto;
import com.seating.adapters.out.dto.event.EventForPagesDto;
import com.seating.ports.in.interfaces.GetEventUseCase;
import com.seating.ports.in.interfaces.GetEventsPageUseCase;
import com.seating.ports.in.query.EventFilterQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/event")
public class EventController implements IEvent {

    private final GetEventsPageUseCase getEventsPageUseCase;
    private final GetEventUseCase getEventUseCase;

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
    public ResponseEntity<?> createEvent() {
        return null;
    }

    @Override
    public ResponseEntity<?> editEvent() {
        return null;
    }
}
