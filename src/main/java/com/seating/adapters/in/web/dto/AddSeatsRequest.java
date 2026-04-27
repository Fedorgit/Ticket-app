package com.seating.adapters.in.web.request;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
public class AddSeatsRequest {
    private List<SeatItem> seats;

    @Getter
    public static class SeatItem {
        private String section;
        private String rowNumber;
        private String seatNumber;
        private String category;    // STANDARD, VIP
        private String ticketType;  // STANDARD, VIP
        private BigDecimal price;
        private String currency;
    }
}