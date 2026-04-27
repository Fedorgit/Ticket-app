package com.seating.adapters.out.dto.order;

import lombok.Data;
import java.math.BigDecimal;
import java.time.Instant;

@Data
public class OrderHistoryDto {
    private Long      orderId;
    private String    eventName;
    private String    eventId;
    private Instant   eventBeginDate;
    private String    section;
    private String    rowNumber;
    private String    seatNumber;
    private BigDecimal totalAmount;
    private String    currency;
    private String    orderStatus;
    private Instant   createdAt;
    private String    ticketId;
}