package com.seating.ports.in.query;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class EventFilterQuery {
    private String status;
    private String city;
    private Instant fromDate;
    private String name;
}