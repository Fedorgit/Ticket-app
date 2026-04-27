package com.seating.ports.in.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Builder
@Getter
@AllArgsConstructor
public class AddSeatsCommand {
    private final String eventId;
    private final String requesterId;
    private final List<SeatItem> seats;

    @Builder
    @Getter
    @AllArgsConstructor
    public static class SeatItem {
        private final String section;
        private final String rowNumber;
        private final String seatNumber;
        private final String category;    // STANDARD, VIP
        private final String ticketType;  // STANDARD, VIP
        private final BigDecimal price;
        private final String currency;
    }
}