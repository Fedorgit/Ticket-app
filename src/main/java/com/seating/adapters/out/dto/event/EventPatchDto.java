package com.seating.adapters.out.dto.event;


import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;

@Data
public class EventPatchDto {

    @Size(max = 100)
    private String name;            // null = не менять

    private String organizationId;  // null = не менять

    @Size(max = 255)
    private String imageRef;

    private Instant beginDate;
    private Instant endDate;
    private Instant salesStart;
    private Instant salesEnd;

    private String status;          // "sales_open" | "sales_closed" | "cancelled" | "sold_out"

    private Integer placeId;        // ID существующей площадки
}
