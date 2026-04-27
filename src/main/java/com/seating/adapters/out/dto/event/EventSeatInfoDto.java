package com.seating.adapters.out.dto.event;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class EventSeatInfoDto {
    private Long id;
    private String section;
    private String rowNumber;
    private String seatNumber;
    private String category;
    private String ticketType;
    private BigDecimal price;
    private String currency;
    private String status; // "free" | "occupied"
}