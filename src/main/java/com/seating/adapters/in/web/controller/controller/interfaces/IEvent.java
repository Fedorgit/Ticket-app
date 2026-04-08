package com.seating.adapters.in.web.controller.controller.interfaces;

import com.seating.adapters.out.dto.event.EventDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
    public ResponseEntity<?> createEvent();

    @PatchMapping("/edit")
    public ResponseEntity<?> editEvent();



}
