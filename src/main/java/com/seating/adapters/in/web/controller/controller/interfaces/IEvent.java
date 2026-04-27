package com.seating.adapters.in.web.controller.controller.interfaces;

import com.seating.adapters.out.dto.event.EventCreateDto;
import com.seating.adapters.out.dto.event.EventDto;
import com.seating.adapters.out.dto.event.EventPatchDto;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

public interface IEvent {

    @GetMapping("/search-event")
    public ResponseEntity<EventDto> getEvent(String id);

    @GetMapping("/pages")
    public ResponseEntity<?> getEventsPage(
            @RequestParam(defaultValue = "0")                          int page,
            @RequestParam(defaultValue = "20")                         int size,
            @RequestParam(defaultValue = "beginDate,asc")              String sort,
            @RequestParam(required = false)                            String status,
            @RequestParam(required = false)                            String city,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant fromDate,
            @RequestParam(required = false)                         String name
    );

    @PostMapping("/create")
    public ResponseEntity<?> createEvent(
            @RequestBody @Valid EventCreateDto dto,
            @AuthenticationPrincipal Jwt jwt
    );

    @PatchMapping("/edit")
    public ResponseEntity<?> editEvent(
            @PathVariable String eventId,
            @RequestBody @Valid EventPatchDto dto,
            @AuthenticationPrincipal Jwt jwt
    );

    @PostMapping("/add-seats/{id}")
    ResponseEntity<Void> addSeats(
            @PathVariable String id,
            @RequestBody com.seating.adapters.in.web.request.AddSeatsRequest request,
            @AuthenticationPrincipal Jwt jwt
    );
}
