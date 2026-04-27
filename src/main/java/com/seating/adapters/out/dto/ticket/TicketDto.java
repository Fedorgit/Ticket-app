package com.seating.adapters.out.dto.ticket;

import lombok.Data;
import java.math.BigDecimal;
import java.time.Instant;

@Data
public class TicketDto {
    private String    ticketId;
    private String    eventId;
    private String    eventName;
    private Instant   eventBeginDate;
    private String    placeName;
    private String    placeCity;
    private String    section;
    private String    rowNumber;
    private String    seatNumber;
    private String    ticketType;
    private BigDecimal price;
    private String    currency;
    private Instant   issuedAt;
    private Boolean   isUsed;
    private Instant   usedAt;
}