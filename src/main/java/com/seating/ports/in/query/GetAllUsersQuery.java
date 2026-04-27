package com.seating.ports.in.query;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
@AllArgsConstructor
public class GetAllUsersQuery {
    private final int page;
    private final int size;
}
