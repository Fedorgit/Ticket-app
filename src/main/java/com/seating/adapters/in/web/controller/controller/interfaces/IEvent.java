package com.seating.adapters.in.web.controller.controller.interfaces;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;

public interface IEvent {

    @Deprecated(forRemoval = true)
    @GetMapping("/search-event")
    public ResponseEntity<?> getEvent();

    @GetMapping("/pages")
    public ResponseEntity<?> getEventsPage();

    @PostMapping("/create")
    public ResponseEntity<?> createEvent();

    @PatchMapping("/edit")
    public ResponseEntity<?> editEvent();



}
