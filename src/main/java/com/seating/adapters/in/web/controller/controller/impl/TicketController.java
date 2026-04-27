package com.seating.adapters.in.web.controller.controller.impl;

import com.seating.adapters.out.dto.ticket.TicketDto;
import com.seating.ports.in.interfaces.GetTicketsUseCase;
import com.seating.ports.in.query.TicketHistoryQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/ticket")
public class TicketController {

    private final GetTicketsUseCase getTicketsUseCase;

    @GetMapping
    public ResponseEntity<Page<TicketDto>> getTickets(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(getTicketsUseCase.getTickets(
                TicketHistoryQuery.builder()
                        .userId(jwt.getSubject())
                        .page(page)
                        .size(size)
                        .build()));
    }
}