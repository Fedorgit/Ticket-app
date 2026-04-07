package com.seating.adapters.in.web.controller.controller.interfaces;

import com.seating.adapters.out.dto.event.EventSeatDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface IReservation {

    @PostMapping
    public ResponseEntity<?> reserveSeat(@RequestBody EventSeatDto seatDto);

    @DeleteMapping
    public ResponseEntity<?> reserveSeat();


}
