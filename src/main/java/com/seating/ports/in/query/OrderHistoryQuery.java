package com.seating.ports.in.query;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OrderHistoryQuery {
    String userId;
    int    page;
    int    size;
}